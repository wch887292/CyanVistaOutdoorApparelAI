package com.flyqy.outdoorllm.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ChatMessageDTO {
    private Long id;
    private String role;
    private String content;
    private String sources;
    private LocalDateTime createdAt;
}
