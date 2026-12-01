package com.zkxproject.project_display.service;

import com.zkxproject.project_display.entity.AuthSession;
import com.zkxproject.project_display.entity.VerifiedAdmin;
import com.zkxproject.project_display.vo.login.LoginResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class LoginService {

    @Autowired
    AdminAuthService adminAuthService;

    @Autowired
    SessionService sessionService;

    @Autowired
    JwtService jwtService;


    public LoginResponse login(String username, String password) {
        // 1. 校验账号密码。
        VerifiedAdmin admin =
                adminAuthService.verifyCredentials(username, password);

        // 2. 创建会话，SessionService负责保存MySQL和Redis。
        AuthSession session =
                sessionService.createAdminSession(admin.id());

        // 3. 直接使用会话中的数据生成JWT。
        String token = jwtService.createToken(
                session.subjectId(),
                session.id(),
                session.role(),
                session.issuedAt(),
                session.expiresAt()
        );

        // 4. 返回登录结果。
        return new LoginResponse(
                token,
                "Bearer",
                session.role(),
                session.id(),
                new LoginResponse.UserInfo(
                        admin.id().toString(),
                        admin.username(),
                        admin.displayName()
                ),
                session.expiresAt(),
                Instant.now()
        );
    }
}