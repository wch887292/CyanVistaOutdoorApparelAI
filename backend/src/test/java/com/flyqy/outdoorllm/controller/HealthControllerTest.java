package com.flyqy.outdoorllm.controller;

import com.flyqy.outdoorllm.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * AAO - 自动化验收测试 #2：API 路由与状态码验证
 * 无需启动数据库与 Ollama，仅验证路由注册与响应结构。
 */
@WebMvcTest
@Import({JwtUtil.class})
class HealthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OutdoorTextileLLMApplicationTest.AppConfigStub config;

    @Test
    void healthReturns200() throws Exception {
        // 验证 /api/health 端点可访问（不依赖数据库）
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    // 辅助配置类：提供 @Value 所需的属性
    static class AppConfigStub {
        // 实际由 application.yml 提供，此处仅占位确保 Bean 存在
    }
}
