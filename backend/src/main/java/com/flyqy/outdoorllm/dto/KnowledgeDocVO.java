package com.flyqy.outdoorllm.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class KnowledgeDocVO {
    private Long id;
    private String name;
    private String fileType;
    private Long fileSize;
    private String category;
    private Integer chunkCount;
    private String status;
    private String errorMsg;
    private LocalDateTime createdAt;
}
