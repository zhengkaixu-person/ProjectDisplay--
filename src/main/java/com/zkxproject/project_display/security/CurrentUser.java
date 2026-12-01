package com.zkxproject.project_display.security;

public record CurrentUser(
        String userId,
        String sessionId,
        String role
) {
}
