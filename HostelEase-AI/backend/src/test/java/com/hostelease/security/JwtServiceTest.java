package com.hostelease.security;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {
    private static final String SECRET = "unit-test-secret-unit-test-secret-1234";

    @Test void validTokenRoundTrips() {
        JwtService s = new JwtService(SECRET, 5);
        assertEquals("a@b.local", s.validateAndGetSubject(s.generate("a@b.local", "STUDENT")));
    }
    @Test void tamperedTokenRejected() {
        JwtService s = new JwtService(SECRET, 5);
        assertNull(s.validateAndGetSubject(s.generate("a@b.local", "STUDENT") + "x"));
    }
    @Test void expiredTokenRejected() {
        assertNull(new JwtService(SECRET, -1).validateAndGetSubject(new JwtService(SECRET, -1).generate("a@b.local", "STUDENT")));
    }
    @Test void tokenFromOtherKeyRejected() {
        String t = new JwtService(SECRET, 5).generate("a@b.local", "ADMIN");
        assertNull(new JwtService("another-secret-another-secret-another-1", 5).validateAndGetSubject(t));
    }
    @Test void shortSecretRefused() {
        assertThrows(IllegalStateException.class, () -> new JwtService("short", 5));
    }
}
