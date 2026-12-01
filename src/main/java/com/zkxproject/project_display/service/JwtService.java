package com.zkxproject.project_display.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.MalformedJwtException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.Date;

@Service
public class JwtService {
   private static final String ISSUER = "project_display";
   private static final String AUDIENCE="project_display_web";

   private final SecretKey signingKey;
   private final JwtParser parser;

    public JwtService(
            @Value("${app.jwt.secret-base64}") String secretBase64
    ){
        byte[] keybytes = Base64.getDecoder().decode(secretBase64);
        this.signingKey = Keys.hmacShaKeyFor(keybytes);

        this.parser = Jwts.parser()
                .verifyWith(signingKey)
                .requireIssuer(ISSUER).requireAudience(AUDIENCE)
                .sig()
                .clear()
                .add(Jwts.SIG.HS256)
                .and()
                .build();
    }

    public String createToken(
            String subject,
            String sessionId,
            String role,
            Instant issuedAt,
            Instant expiresAt) {
        if(subject == null || subject.isBlank()||sessionId == null || sessionId.isBlank()){
            throw new IllegalArgumentException("身份和会话ID不能为空");
        }
        if(!isSupportedRole(role)){
            throw new IllegalArgumentException("不支持角色");
        }
        Instant issued = issuedAt.truncatedTo(ChronoUnit.SECONDS);
        Instant expires = expiresAt.truncatedTo(ChronoUnit.SECONDS);

        if(!expires.isAfter(issued)){
            throw new IllegalArgumentException("到期时间必须晚于签发时间");
        }
        return Jwts.builder()
                .issuer(ISSUER)
                .audience().add(AUDIENCE).and()
                .subject(subject)
                .claim("sid", sessionId)
                .claim("role", role)
                .issuedAt(Date.from(issued))
                .expiration(Date.from(expires))
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
        
    }
    public Claims parseToken(String token) {
        Claims claims = parser.parseSignedClaims(token).getPayload();

        String subject = claims.getSubject();
        String sessionId = claims.get("sid", String.class);
        String role = claims.get("role", String.class);

        if (subject == null || subject.isBlank()
                || sessionId == null || sessionId.isBlank()
                || !isSupportedRole(role)
                || claims.getIssuedAt() == null
                || claims.getExpiration() == null
                || !claims.getExpiration().after(claims.getIssuedAt())) {
            throw new MalformedJwtException("Token身份或时间字段不合法");
        }
        return claims;
    }

    private boolean isSupportedRole(String role) {
        return "ADMIN".equals(role) || "VISITOR".equals(role);
    }

}

