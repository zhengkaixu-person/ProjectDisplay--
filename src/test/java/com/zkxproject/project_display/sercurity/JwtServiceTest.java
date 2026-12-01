package com.zkxproject.project_display.sercurity;

import com.zkxproject.project_display.service.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Encoders;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService newJwtService() {
        String testSecret = Encoders.BASE64.encode(
                Jwts.SIG.HS256.key().build().getEncoded()
        );

        return new JwtService(testSecret);
    }

    @Test
    void validTokenCanBeParsed() {
        JwtService service = newJwtService();

        Instant now = Instant.now();
        String sessionId = UUID.randomUUID().toString();

        String token = service.createToken(
                "1", sessionId, "ADMIN",
                now, now.plusSeconds(120)
        );

        Claims claims = service.parseToken(token);

        assertEquals("1", claims.getSubject());
        assertEquals(sessionId, claims.get("sid", String.class));
        assertEquals("ADMIN", claims.get("role", String.class));
    }

    @Test
    void expiredTokenIsRejected() {
        JwtService service = newJwtService();
        Instant now = Instant.now();

        String token = service.createToken(
                "1", UUID.randomUUID().toString(), "ADMIN",
                now.minusSeconds(120), now.minusSeconds(60)
        );

        assertThrows(
                ExpiredJwtException.class,
                () -> service.parseToken(token)
        );
    }

    @Test
    void tokenSignedWithAnotherKeyIsRejected() {
        JwtService issuer = newJwtService();
        JwtService anotherService = newJwtService();

        Instant now = Instant.now();

        String token = issuer.createToken(
                "1", UUID.randomUUID().toString(), "ADMIN",
                now, now.plusSeconds(120)
        );

        assertThrows(
                JwtException.class,
                () -> anotherService.parseToken(token)
        );
    }
}