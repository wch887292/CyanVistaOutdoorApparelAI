package com.flyqy.outdoorllm.dto;

import lombok.Data;

@Data
public class ChatRequest {
    private Long sessionId;
    private String message;
    private String category;
    private boolean enableRag;
    private int topK; // 检索最大相关片段数，默认3
}
