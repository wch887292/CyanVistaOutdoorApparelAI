package com.flyqy.outdoorllm.service;

import com.flyqy.outdoorllm.config.OllamaConfig;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

/**
 * Ollama 模型调用客户端
 * 支持 Qwen2.5 等开源模型的文本生成与 embedding 检索
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OllamaClient {

    private final OllamaConfig config;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    /**
     * 调用 Ollama 生成文本
     */
    public String generate(String prompt, String userInput) {
        String url = config.getBaseUrl() + "/api/generate";
        Map<String, Object> body = new HashMap<>();
        body.put("model", config.getModelName());
        body.put("prompt", prompt);
        body.put("stream", false);
        body.put("options", Map.of(
                "temperature", 0.3,
                "num_predict", 2048
        ));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        try {
            log.debug("Ollama调用: model={}, prompt length={}", config.getModelName(), prompt.length());
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            JsonNode json = objectMapper.readTree(response.getBody());
            return json.path("response").asText();
        } catch (Exception e) {
            log.error("Ollama调用失败: {}", e.getMessage());
            throw new RuntimeException("AI服务调用失败: " + e.getMessage(), e);
        }
    }

    /**
     * 调用 Ollama 生成向量嵌入（用于RAG检索）
     */
    public float[] embed(String text) {
        String url = config.getBaseUrl() + "/api/embeddings";
        Map<String, Object> body = new HashMap<>();
        body.put("model", config.getEmbeddingModel());
        body.put("prompt", text);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            JsonNode json = objectMapper.readTree(response.getBody());
            JsonNode embedding = json.path("embedding");
            float[] result = new float[embedding.size()];
            for (int i = 0; i < embedding.size(); i++) {
                result[i] = (float) embedding.get(i).asDouble();
            }
            return result;
        } catch (Exception e) {
            log.error("向量嵌入失败: {}", e.getMessage());
            throw new RuntimeException("向量生成失败: " + e.getMessage(), e);
        }
    }
}
