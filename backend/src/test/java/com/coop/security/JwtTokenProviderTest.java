package com.coop.security;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JWT Token 工具类单元测试
 */
class JwtTokenProviderTest {

    private JwtTokenProvider jwtTokenProvider;
    private static final String SECRET = "bXlTZWNyZXRLZXlGb3JKV1RUb2tlbkdlbmVyYXRpb25NdXN0QmVBdExlYXN0MjU2Qml0c0xvbmchfQ==";

    @BeforeEach
    void setUp() {
        jwtTokenProvider = new JwtTokenProvider(SECRET, 7200000, 604800000);
    }

    @Test
    void generateAccessToken_ShouldContainCorrectClaims() {
        String token = jwtTokenProvider.generateAccessToken(1, "admin", "ADMIN");
        assertNotNull(token);

        Claims claims = jwtTokenProvider.parseClaims(token);
        assertEquals("1", claims.getSubject());
        assertEquals("admin", claims.get("username", String.class));
        assertEquals("ADMIN", claims.get("role", String.class));
        assertEquals("access", claims.get("type", String.class));
    }

    @Test
    void generateToken_WithManagerRole_ShouldWork() {
        String token = jwtTokenProvider.generateAccessToken(2, "CK", "MANAGER");
        assertEquals("MANAGER", jwtTokenProvider.getRole(token));
    }

    @Test
    void generateRefreshToken_ShouldBeRefreshType() {
        String token = jwtTokenProvider.generateRefreshToken(1, "admin", "ADMIN");
        assertNotNull(token);
        assertTrue(jwtTokenProvider.isRefreshToken(token));
    }

    @Test
    void generateAccessToken_ShouldNotBeRefreshToken() {
        String token = jwtTokenProvider.generateAccessToken(1, "admin", "ADMIN");
        assertFalse(jwtTokenProvider.isRefreshToken(token));
    }

    @Test
    void validateToken_WithValidToken_ShouldReturnTrue() {
        String token = jwtTokenProvider.generateAccessToken(1, "admin", "ADMIN");
        assertTrue(jwtTokenProvider.validateToken(token));
    }

    @Test
    void validateToken_WithInvalidToken_ShouldReturnFalse() {
        assertFalse(jwtTokenProvider.validateToken("invalid.token.here"));
    }

    @Test
    void validateToken_WithEmptyToken_ShouldReturnFalse() {
        assertFalse(jwtTokenProvider.validateToken(""));
    }

    @Test
    void validateToken_WithNullToken_ShouldReturnFalse() {
        assertFalse(jwtTokenProvider.validateToken(null));
    }

    @Test
    void getUserId_ShouldReturnCorrectUserId() {
        String token = jwtTokenProvider.generateAccessToken(42, "testuser", "MEMBER");
        assertEquals(42, jwtTokenProvider.getUserId(token));
    }

    @Test
    void getUsername_ShouldReturnCorrectUsername() {
        String token = jwtTokenProvider.generateAccessToken(1, "admin", "ADMIN");
        assertEquals("admin", jwtTokenProvider.getUsername(token));
    }

    @Test
    void getRole_ShouldReturnCorrectRole() {
        String token = jwtTokenProvider.generateAccessToken(1, "admin", "ADMIN");
        assertEquals("ADMIN", jwtTokenProvider.getRole(token));
    }

    @Test
    void expiredToken_ShouldFailValidation() {
        // 创建一个立即过期的 provider（0 毫秒过期）
        JwtTokenProvider expiredProvider = new JwtTokenProvider(SECRET, -1, -1);
        String token = expiredProvider.generateAccessToken(1, "admin", "ADMIN");
        assertFalse(jwtTokenProvider.validateToken(token));
    }
}
