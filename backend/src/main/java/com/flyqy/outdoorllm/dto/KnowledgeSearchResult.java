package com.flyqy.outdoorllm.dto;

import lombok.Data;

@Data
public class KnowledgeSearchResult {
    private String docName;
    private String content;
    private double score;
}