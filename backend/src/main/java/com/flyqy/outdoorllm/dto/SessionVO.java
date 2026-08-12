package com.flyqy.outdoorllm.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class SessionVO {
    private Long id;
    private String title;
    private String category;
    private LocalDateTime createdAt;
    private Long messageCount;
}
