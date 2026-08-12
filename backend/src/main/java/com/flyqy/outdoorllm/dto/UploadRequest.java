package com.flyqy.outdoorllm.dto;

import lombok.Data;

@Data
public class UploadRequest {
    private String name;
    private String category; // 研发设计、生产工艺、供应链、场景应用、营销销售、跨境合规、企业经营
}
