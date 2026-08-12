package com.flyqy.outdoorllm.service;

import com.flyqy.outdoorllm.dto.KnowledgeSearchResult;
import com.flyqy.outdoorllm.entity.DocChunk;
import com.flyqy.outdoorllm.entity.KnowledgeDoc;
import com.flyqy.outdoorllm.repository.DocChunkRepository;
import com.flyqy.outdoorllm.repository.KnowledgeDocRepository;
import com.flyqy.outdoorllm.service.vector.SearchHit;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * RAG 检索公共能力：关键词降级检索 + 命中结果组装。
 * 被 {@link KnowledgeSearchServiceImpl}(MySQL) 与 {@link MilvusKnowledgeSearchServiceImpl}(Milvus)
 * 两个实现类共用，避免重复代码。
 */
@Component
@RequiredArgsConstructor
public class RagSearchSupport {

    private final DocChunkRepository chunkRepository;
    private final KnowledgeDocRepository docRepository;

    /** 向量检索命中 → 知识库结果（加载切片文本与文档名） */
    public List<KnowledgeSearchResult> assemble(List<SearchHit> hits, float minScore) {
        Map<Long, String> docNameMap = docRepository.findAll().stream()
                .collect(Collectors.toMap(KnowledgeDoc::getId, KnowledgeDoc::getName, (a, b) -> a));

        List<KnowledgeSearchResult> results = new ArrayList<>();
        for (SearchHit h : hits) {
            if (h.getScore() < minScore) continue;
            DocChunk c = chunkRepository.findById(h.getChunkId()).orElse(null);
            if (c == null) continue;
            KnowledgeSearchResult r = new KnowledgeSearchResult();
            r.setContent(c.getContent());
            r.setScore(round(h.getScore()));
            r.setDocName(docNameMap.getOrDefault(c.getDocId(), "未知文档"));
            results.add(r);
        }
        return results;
    }

    /** 关键词/二元组重叠度检索（当向量库不可用时降级使用，无需 GPU） */
    public List<KnowledgeSearchResult> keywordSearch(String query, String category, int topK) {
        List<DocChunk> chunks = (category == null || category.isBlank())
                ? chunkRepository.findAll()
                : chunkRepository.findByDocCategory(category);
        if (chunks.isEmpty()) return Collections.emptyList();

        Map<Long, String> docNameMap = docRepository.findAll().stream()
                .collect(Collectors.toMap(KnowledgeDoc::getId, KnowledgeDoc::getName, (a, b) -> a));

        List<ScoredChunk> scored = new ArrayList<>();
        for (DocChunk c : chunks) {
            double score = keywordScore(query, c.getContent());
            if (score > 0.0) scored.add(new ScoredChunk(c, score));
        }
        scored.sort(Comparator.comparingDouble(s -> -s.score));

        List<KnowledgeSearchResult> results = new ArrayList<>();
        for (int i = 0; i < Math.min(topK, scored.size()); i++) {
            ScoredChunk s = scored.get(i);
            KnowledgeSearchResult r = new KnowledgeSearchResult();
            r.setDocName(docNameMap.getOrDefault(s.chunk.getDocId(), "未知文档"));
            r.setContent(s.chunk.getContent());
            r.setScore(round(s.score));
            results.add(r);
        }
        return results;
    }

    /** 关键词/二元组重叠度评分（0~1） */
    public double keywordScore(String query, String content) {
        if (content == null || content.isBlank()) return 0.0;
        Set<String> qTerms = tokenize(query);
        if (qTerms.isEmpty()) return 0.0;
        String lower = content.toLowerCase();
        long hit = qTerms.stream().filter(lower::contains).count();
        return (double) hit / qTerms.size();
    }

    /** 分词：英文按空白，中文按二元组（bigram），提升短查询召回 */
    public Set<String> tokenize(String text) {
        Set<String> terms = new HashSet<>();
        if (text == null || text.isBlank()) return terms;
        String lower = text.toLowerCase();
        for (String w : lower.split("[^a-z0-9]+")) {
            if (w.length() >= 2) terms.add(w);
        }
        StringBuilder cjk = new StringBuilder();
        for (char ch : lower.toCharArray()) {
            if (ch >= 0x4e00 && ch <= 0x9fff) {
                cjk.append(ch);
            } else {
                addBigrams(terms, cjk.toString());
                cjk.setLength(0);
            }
        }
        addBigrams(terms, cjk.toString());
        return terms;
    }

    private void addBigrams(Set<String> terms, String s) {
        for (int i = 0; i + 1 < s.length(); i++) {
            terms.add(s.substring(i, i + 2));
        }
    }

    private double round(double v) {
        return Math.round(v * 10000.0) / 10000.0;
    }

    private static class ScoredChunk {
        final DocChunk chunk;
        final double score;
        ScoredChunk(DocChunk chunk, double score) {
            this.chunk = chunk;
            this.score = score;
        }
    }
}
