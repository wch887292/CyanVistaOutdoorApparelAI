package com.flyqy.outdoorllm.service;

import com.flyqy.outdoorllm.dto.KnowledgeSearchResult;
import com.flyqy.outdoorllm.service.vector.MilvusVectorStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Milvus 模式下的 RAG 检索实现（生产级向量库）。
 * 与 {@link KnowledgeSearchServiceImpl} 互斥激活（由 Spring profile 控制）。
 * 同样在向量库不可用时降级为关键词检索。
 */
@Slf4j
@Service
@Profile("milvus")
@RequiredArgsConstructor
public class MilvusKnowledgeSearchServiceImpl implements KnowledgeSearchService {

    private final EmbeddingService embeddingService;
    private final MilvusVectorStore vectorStore;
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
