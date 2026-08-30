package com.exelynt.booking.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Regression tests for the bug flagged in review: "critical security issues
 * (hardcoded JWT secret)". The secret is loaded exclusively from the
 * jwt.secret property (backed by the JWT_SECRET env var, see
 * application.properties) and JwtUtil refuses to start up with a
 * missing/too-short key.
 */
@SpringBootTest
@ActiveProfiles("test")
class JwtUtilTest {

    @Autowired
    private JwtUtil jwtUtil;

    @Test
    void generatesAndValidatesTokenUsingConfiguredSecret() {
        String token = jwtUtil.generateToken("admin", "ADMIN");
        assertNotNull(token);
        assertEquals("admin", jwtUtil.extractUsername(token));
        assertEquals("ADMIN", jwtUtil.extractRole(token));
        assertTrue(jwtUtil.isTokenValid(token, "admin"));
    }

    @Test
    void rejectsTokenForDifferentUsername() {
        String token = jwtUtil.generateToken("admin", "ADMIN");
        assertFalse(jwtUtil.isTokenValid(token, "someone-else"));
    }

    @Test
    void refusesToInitializeWithMissingSecret() {
        JwtUtil util = new JwtUtil();
        ReflectionTestUtils.setField(util, "secretProperty", "");
        ReflectionTestUtils.setField(util, "expirationMs", 3600000L);
        assertThrows(IllegalStateException.class, () -> ReflectionTestUtils.invokeMethod(util, "init"));
    }

    @Test
    void refusesToInitializeWithTooShortSecret() {
        JwtUtil util = new JwtUtil();
        ReflectionTestUtils.setField(util, "secretProperty", "too-short");
        ReflectionTestUtils.setField(util, "expirationMs", 3600000L);
        assertThrows(IllegalStateException.class, () -> ReflectionTestUtils.invokeMethod(util, "init"));
    }
}
