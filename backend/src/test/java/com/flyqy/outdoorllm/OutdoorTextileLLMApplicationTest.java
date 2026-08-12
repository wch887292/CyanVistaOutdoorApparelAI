package com.flyqy.outdoorllm;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * AAO - 自动化验收测试 #1：应用上下文加载验证
 * 验证 Spring Boot 能正常启动，所有 Bean 注入无歧义。
 */
@SpringBootTest
@ActiveProfiles("test")
class OutdoorTextileLLMApplicationTest {

    @Test
    void contextLoads() {
        // 仅验证上下文加载成功，Spring 自动注入所有 @Bean/@Service
    }
}
