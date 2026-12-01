package com.zkxproject.project_display.entity;

import java.time.Instant;

public record AuthSession(
        String id,
        String subjectId,
        String role,
        Instant issuedAt,
        Instant expiresAt,
        Instant revokedAt
) {
}
