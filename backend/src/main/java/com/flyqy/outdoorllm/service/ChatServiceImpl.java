package com.flyqy.outdoorllm.service;

import com.flyqy.outdoorllm.dto.ChatMessageDTO;
import com.flyqy.outdoorllm.dto.ChatRequest;
import com.flyqy.outdoorllm.dto.ChatResponse;
import com.flyqy.outdoorllm.dto.KnowledgeSearchResult;
import com.flyqy.outdoorllm.dto.SessionVO;
import com.flyqy.outdoorllm.entity.ChatMessage;
import com.flyqy.outdoorllm.entity.ChatSession;
import com.flyqy.outdoorllm.entity.IndustryTerm;
import com.flyqy.outdoorllm.repository.ChatMessageRepository;
import com.flyqy.outdoorllm.repository.ChatSessionRepository;
import com.flyqy.outdoorllm.repository.IndustryTermRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    private final ChatSessionRepository sessionRepository;
    private final ChatMessageRepository messageRepository;
    private final IndustryTermRepository termRepository;
    private final OllamaClient ollamaClient;
    private final KnowledgeSearchService knowledgeSearchService;

    private static final String SYSTEM_PROMPT = """
            你是户纺智芯大模型 OutdoorTextile-LLM，专注于服饰与户外用品行业的垂直AI助手。
            由晋江市飞虹智科技企业管理有限公司飞扬企源研发中心开发，负责人吴赐虹。
            知识领域：面料性能、工艺标准、供应链、跨境合规、产品设计、质检规范。
            回答规则：
            1. 优先基于提供的知识库内容回答，标注来源
            2. 不确定时明确提示"仅供参考，请人工核对"
            3. 涉及价格、工艺参数计算时需提示人工复核
            4. 问题超出知识范围时如实说明
            5. 输出专业、简洁、结构化
            """;

    @Override
    public ChatResponse chat(ChatRequest request) {
        long startTime = System.currentTimeMillis();

        StringBuilder context = new StringBuilder();
        if (request.getSessionId() != null) {
            List<ChatMessage> history = messageRepository
                    .findBySessionIdOrderByCreatedAtAsc(request.getSessionId());
            for (int i = Math.max(0, history.size() - 6); i < history.size(); i++) {
                ChatMessage msg = history.get(i);
                context.append(msg.getRole().equals("user") ? "用户：" : "助手：")
                       .append(msg.getContent()).append("\n");
            }
        }
        context.append("用户：").append(request.getMessage()).append("\n助手：");

        String retrievedContext = "";
        String sourceDoc = "";
        String sourceContent = "";
        boolean hasRagSource = false;

        if (request.isEnableRag() && request.getTopK() > 0) {
            List<KnowledgeSearchResult> results = knowledgeSearchService
                    .search(request.getMessage(), request.getCategory(), request.getTopK());
            if (!results.isEmpty()) {
                retrievedContext = results.stream()
                        .map(KnowledgeSearchResult::getContent)
                        .collect(Collectors.joining("\n\n"));
                sourceDoc = results.get(0).getDocName();
                sourceContent = results.get(0).getContent().substring(0,
                        Math.min(200, results.get(0).getContent().length()));
                hasRagSource = true;
            }
        }

        List<IndustryTerm> terms = termRepository.searchByKeyword(request.getMessage());
        String termsHint = terms.isEmpty() ? ""
                : "\n\n【相关术语参考】" + terms.stream()
                    .map(t -> t.getTerm() + "：" + t.getDefinition())
                    .collect(Collectors.joining("\n"));

        String fullPrompt = SYSTEM_PROMPT
                + (hasRagSource ? "\n\n【知识库参考内容】\n" + retrievedContext : "")
                + termsHint
                + "\n\n" + context;

        String answer;
        boolean hallucinationWarning = false;
        try {
            answer = ollamaClient.generate(fullPrompt, request.getMessage());
            if (answer.contains("不确定") || answer.contains("仅供参考") || answer.contains("人工复核")) {
                hallucinationWarning = true;
            }
        } catch (Exception e) {
            log.error("Ollama调用失败", e);
            answer = "抱歉，AI服务暂时不可用，请稍后再试。";
        }

        long latency = System.currentTimeMillis() - startTime;

        Long sid = request.getSessionId();
        if (sid == null) {
            String title = request.getMessage().length() > 50
                    ? request.getMessage().substring(0, 50) : request.getMessage();
            sid = createSession(title, request.getCategory());
        }
        saveMessage(sid, "user", request.getMessage(), null);
        saveMessage(sid, "assistant", answer, sourceDoc);

        ChatResponse resp = new ChatResponse();
        resp.setSessionId(sid);
        resp.setAnswer(answer);
        resp.setSourceDoc(sourceDoc);
        resp.setSourceContent(sourceContent);
        resp.setLatencyMs(latency);
        resp.setHallucinationWarning(hallucinationWarning);
        return resp;
    }

    @Override
    @Transactional
    public Long createSession(String title, String category) {
        ChatSession session = new ChatSession();
        session.setTitle(title);
        session.setCategory(category);
        ChatSession saved = sessionRepository.save(session);
        return saved.getId();
    }

    @Override
    public List<ChatMessageDTO> getSessionMessages(Long sessionId) {
        return messageRepository.findBySessionIdOrderByCreatedAtAsc(sessionId)
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    public List<SessionVO> listSessions() {
        return sessionRepository.findAll()
                .stream().map(s -> {
                    SessionVO vo = new SessionVO();
                    vo.setId(s.getId());
                    vo.setTitle(s.getTitle());
                    vo.setCategory(s.getCategory());
                    vo.setCreatedAt(s.getCreatedAt());
                    vo.setMessageCount((long) messageRepository.findBySessionIdOrderByCreatedAtAsc(s.getId()).size());
                    return vo;
                }).sorted(Comparator.comparing(SessionVO::getCreatedAt).reversed())
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteSession(Long sessionId) {
        messageRepository.deleteBySessionId(sessionId);
        sessionRepository.deleteById(sessionId);
    }

    private void saveMessage(Long sessionId, String role, String content, String sources) {
        ChatMessage msg = new ChatMessage();
        msg.setSessionId(sessionId);
        msg.setRole(role);
        msg.setContent(content);
        msg.setSources(sources);
        messageRepository.save(msg);
    }

    private ChatMessageDTO toDTO(ChatMessage msg) {
        ChatMessageDTO dto = new ChatMessageDTO();
        dto.setId(msg.getId());
        dto.setRole(msg.getRole());
        dto.setContent(msg.getContent());
        dto.setSources(msg.getSources());
        dto.setCreatedAt(msg.getCreatedAt());
        return dto;
    }
}
