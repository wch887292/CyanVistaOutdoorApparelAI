package com.flyqy.outdoorllm.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * AAO - 自动化验收测试 #4：JWT 令牌生成与解析验证
 */
class JwtUtilTest {

    private final JwtUtil jwtUtil = new JwtUtil("test-secret-key-for-unit-test");

    @Test
    void generateTokenReturnsNonEmpty() {
        String token = jwtUtil.generateToken("admin");
        assertNotNull(token);
        assertFalse(token.isBlank());
        assertTrue(token.startsWith("eyJ"));
    }

    @Test
    void extractUsernameReturnsCorrectValue() {
        String username = "testuser";
        String token = jwtUtil.generateToken(username);
        assertEquals(username, jwtUtil.extractUsername(token));
    }

    @Test
    void isTokenValidReturnsTrueForValidToken() {
        String token = jwtUtil.generateToken("admin");
        assertTrue(jwtUtil.isTokenValid(token, "admin"));
    }

    @Test
    void isTokenValidReturnsFalseForWrongUser() {
        String token = jwtUtil.generateToken("admin");
        assertFalse(jwtUtil.isTokenValid(token, "other"));
    }

    @Test
    void isTokenValidReturnsFalseForInvalidToken() {
        assertFalse(jwtUtil.isTokenValid("invalid-token", "admin"));
    }
}
