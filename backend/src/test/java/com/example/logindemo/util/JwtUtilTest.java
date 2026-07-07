package com.example.logindemo.util;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret", "testSecretKeyForJwtThatIsLongEnoughForHS256Algorithm");
        ReflectionTestUtils.setField(jwtUtil, "expiration", 7200L);
    }

    @Test
    void generateToken_ShouldReturnNonNullToken() {
        String token = jwtUtil.generateToken(1L, "testuser");
        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    void validateToken_WithValidToken_ShouldReturnTrue() {
        String token = jwtUtil.generateToken(1L, "testuser");
        assertTrue(jwtUtil.validateToken(token));
    }

    @Test
    void validateToken_WithInvalidToken_ShouldReturnFalse() {
        assertFalse(jwtUtil.validateToken("invalid.token.here"));
    }

    @Test
    void validateToken_WithNullToken_ShouldReturnFalse() {
        assertFalse(jwtUtil.validateToken(null));
    }

    @Test
    void extractClaims_ShouldReturnCorrectUserId() {
        String token = jwtUtil.generateToken(42L, "admin");
        Claims claims = jwtUtil.extractClaims(token);
        assertNotNull(claims);
        assertEquals("42", claims.getSubject());
        assertEquals("admin", claims.get("username"));
    }

    @Test
    void extractClaims_ShouldReturnCorrectUsername() {
        String token = jwtUtil.generateToken(1L, "myuser");
        Claims claims = jwtUtil.extractClaims(token);
        assertEquals("1", claims.getSubject());
        assertEquals("myuser", claims.get("username"));
    }
}
