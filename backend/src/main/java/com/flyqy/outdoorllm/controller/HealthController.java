package com.flyqy.outdoorllm.controller;

import com.flyqy.outdoorllm.dto.ApiResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/health")
public class HealthController {

    @Value("${app.name:户纺智芯大模型}")
    private String appName;
    @Value("${app.version:1.0.0-MVP}")
    private String version;
    @Value("${app.company:}")
    private String company;
    @Value("${app.center:}")
    private String center;
    @Value("${app.leader:}")
    private String leader;

    @GetMapping
    public ApiResponse<Map<String, Object>> health() {
        return ApiResponse.success(Map.of(
                "app", appName,
                "version", version,
                "company", company,
                "center", center,
                "leader", leader,
                "status", "running"
        ));
    }
}
