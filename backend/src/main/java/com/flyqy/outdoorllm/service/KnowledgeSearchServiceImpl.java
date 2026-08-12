package com.flyqy.outdoorllm.service;

import com.flyqy.outdoorllm.dto.KnowledgeSearchResult;
import com.flyqy.outdoorllm.service.vector.VectorStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 默认 RAG 检索实现（MySQL 向量库模式）。
 * 策略：Ollama 向量可用 → 进程内余弦检索；否则 → 关键词降级检索。
 * 仅在非 milvus profile 下激活；milvus profile 由 {@link MilvusKnowledgeSearchServiceImpl} 接管。
 */
@Slf4j
@Service
@Profile("!milvus")
@RequiredArgsConstructor
public class KnowledgeSearchServiceImpl implements KnowledgeSearchService {

    private final EmbeddingService embeddingService;
    private final VectorStore vectorStore;
    private final RagSearchSupport support;

    @Override
    public List<KnowledgeSearchResult> search(String query, String category, int topK) {
        float[] queryVec = embeddingService.embed(query);
        if (queryVec != null && vectorStore.available()) {
            return support.assemble(vectorStore.search(queryVec, topK, category), 0f);
        }
        return support.keywordSearch(query, category, topK);
    }
}
