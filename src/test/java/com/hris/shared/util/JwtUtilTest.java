package com.hris.shared.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private final JwtUtil jwtUtil = new JwtUtil();

    @Test
    void testGenerateAndExtractResetToken() {
        String email = "user@example.com";
        String token = jwtUtil.generateResetToken(email);

        assertNotNull(token);
        assertFalse(token.isBlank());
        assertEquals(email, jwtUtil.extractEmail(token));
    }

    @Test
    void testIsValidToken() {
        String token = jwtUtil.generateResetToken("user@example.com");

        assertTrue(jwtUtil.isValid(token));
    }

    @Test
    void testIsValidTokenWithInvalidToken() {
        assertFalse(jwtUtil.isValid("invalid.token.string"));
    }

    @Test
    void testIsValidTokenWithEmptyString() {
        assertFalse(jwtUtil.isValid(""));
    }
}
