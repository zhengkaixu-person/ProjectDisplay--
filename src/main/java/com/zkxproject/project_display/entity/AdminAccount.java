package com.zkxproject.project_display.entity;

public record AdminAccount(
        Long id,
        String username,
        String passwordHash,
        String displayName,
        Integer enable
) {
}
