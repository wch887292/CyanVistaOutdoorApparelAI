package com.flyqy.outdoorllm.service;

import com.flyqy.outdoorllm.service.OllamaClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 向量嵌入服务：封装 Ollama embedding 调用。
 * 当 Ollama 未部署或不可用时返回 null，由检索层自动降级为关键词检索，
 * 保证系统在无 GPU 环境下仍可端到端运行。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmbeddingService {

    private final OllamaClient ollamaClient;

    public float[] embed(String text) {
        try {
            return ollamaClient.embed(text);
        } catch (Exception e) {
            log.warn("向量生成不可用（Ollama 未连接？），将降级为关键词检索: {}", e.getMessage());
            return null;
        }
    }
}
