package com.zkxproject.project_display.mapper;

import com.zkxproject.project_display.entity.AdminAccount;
import com.zkxproject.project_display.mapper.AdminMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class AdminMapperTest {

    @Autowired
    private AdminMapper adminMapper;

    @Test
    void canFindAdminByUsername() {
        AdminAccount admin = adminMapper.selectByUsername("admin");

        assertNotNull(admin, "数据库中没有找到 admin 账号");
        assertEquals(1L, admin.id().longValue());
        assertEquals("admin", admin.username());
        assertEquals(1, admin.enable().intValue());

        assertNotNull(admin.passwordHash());
        assertFalse(admin.passwordHash().isBlank());
    }

    @Test
    void missingUsernameReturnsNull() {
        AdminAccount admin =
                adminMapper.selectByUsername("nonexistent-test-user");

        assertNull(admin);
    }
}