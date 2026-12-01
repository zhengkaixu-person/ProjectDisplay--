package com.zkxproject.project_display.service;

import com.zkxproject.project_display.exception.BusinessException;
import com.zkxproject.project_display.entity.VerifiedAdmin;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class AdminAuthServiceTest {

    @Autowired
    private AdminAuthService adminAuthService;

    @Test
    void correctPasswordPasses() {
        String password = "abc123456";

        assertNotNull(password, "请配置 TEST_ADMIN_PASSWORD");

        VerifiedAdmin admin =
                adminAuthService.verifyCredentials("admin", password);

        assertEquals(1L, admin.id().longValue());
        assertEquals("admin", admin.username());
    }

    @Test
    void nonexistentUsernameIsRejected() {
        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> adminAuthService.verifyCredentials(
                        "nonexistent-test-user",
                        "test-password"
                )
        );

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatus());
        assertEquals("用户名或密码错误", exception.getMessage());
    }
}