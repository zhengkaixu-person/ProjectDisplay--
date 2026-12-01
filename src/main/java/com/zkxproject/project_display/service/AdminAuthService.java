package com.zkxproject.project_display.service;

import com.zkxproject.project_display.entity.AdminAccount;
import com.zkxproject.project_display.exception.BusinessException;
import com.zkxproject.project_display.mapper.AdminMapper;
import com.zkxproject.project_display.entity.VerifiedAdmin;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Service
public class AdminAuthService {

    private final AdminMapper adminMapper;
    private final PasswordEncoder passwordEncoder;
    private final String dummyPasswordHash;

    public AdminAuthService(
            AdminMapper adminMapper,
            PasswordEncoder passwordEncoder) {

        this.adminMapper = adminMapper;
        this.passwordEncoder = passwordEncoder;

        // 用户不存在时也执行一次密码校验。
        this.dummyPasswordHash =
                passwordEncoder.encode("unused-dummy-password");
    }

    public VerifiedAdmin verifyCredentials(
            String username,
            String password) {

        if (username == null || username.isBlank()
                || password == null || password.isBlank()) {
            throw new BusinessException(
                    HttpStatus.BAD_REQUEST,
                    "用户名和密码不能为空"
            );
        }

        if (username.length() > 64
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BusinessException(
                    HttpStatus.BAD_REQUEST,
                    "用户名或密码长度超出限制"
            );
        }

        AdminAccount admin =
                adminMapper.selectByUsername(username.trim());

        String storedHash = admin == null
                ? dummyPasswordHash
                : admin.passwordHash();

        boolean passwordMatches =
                passwordEncoder.matches(password, storedHash);

        if (admin == null
                || !passwordMatches
                || !Integer.valueOf(1).equals(admin.enable())) {
            throw new BusinessException(
                    HttpStatus.UNAUTHORIZED,
                    "用户名或密码错误"
            );
        }

        return new VerifiedAdmin(
                admin.id(),
                admin.username(),
                admin.displayName()
        );
    }
}