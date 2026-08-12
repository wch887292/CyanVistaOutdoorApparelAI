package com.flyqy.outdoorllm.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "ollama")
public class OllamaConfig {
    private String baseUrl = "http://localhost:11434";
    private String modelName = "qwen2.5:14b";
    private int timeoutSeconds = 120;
    private String embeddingModel = "nomic-embed-text";
}
