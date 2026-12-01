package com.zkxproject.project_display.controller;


import com.zkxproject.project_display.common.Result;
import com.zkxproject.project_display.mapper.AdminMapper;
import com.zkxproject.project_display.security.CurrentUser;
import com.zkxproject.project_display.service.AdminAuthService;
import com.zkxproject.project_display.service.LoginService;
import com.zkxproject.project_display.vo.login.LoginRequest;
import com.zkxproject.project_display.vo.login.LoginResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dev")
public class AdminController {
    @Autowired
    AdminAuthService adminAuthService;
    @Autowired
    private AdminMapper adminMapper;
    @Autowired
    LoginService loginService;

    @PostMapping("/loginAdmin")
    public Result<LoginResponse> loginAdmin(
            @Valid @RequestBody LoginRequest request) {

        return Result.success(
                loginService.login(
                        request.username(),
                        request.password()
                )
        );
    }

    @GetMapping("/auth/me")
    public Result<CurrentUser> me(
            @AuthenticationPrincipal CurrentUser currentUser
    ){
        return Result.success(currentUser);
    }
}
