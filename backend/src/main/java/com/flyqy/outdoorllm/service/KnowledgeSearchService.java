package com.flyqy.outdoorllm.service;

import com.flyqy.outdoorllm.dto.KnowledgeSearchResult;
import java.util.List;

public interface KnowledgeSearchService {
    List<KnowledgeSearchResult> search(String query, String category, int topK);
}
