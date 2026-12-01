package com.zkxproject.project_display.vo.login;

import java.time.Instant;

public record LoginResponse(
        String token,
        String tokenType,
        String role,
        String sessionId,
        UserInfo user,
        Instant expiresAt,
        Instant serverTime
) {

    public record UserInfo(
            String id,
            String userName,
            String displayName
    ) {
    }
}