package com.flyqy.outdoorllm.dto;

import lombok.Data;

@Data
public class ChatResponse {
    private Long sessionId;
    private String answer;
    private String sourceDoc; // 来源文档名称
    private String sourceContent; // 匹配的知识片段
    private long latencyMs;
    private boolean hallucinationWarning;
}
