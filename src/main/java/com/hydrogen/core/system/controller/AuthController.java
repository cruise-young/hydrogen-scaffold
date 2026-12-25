package com.hydrogen.core.system.controller;

import com.hydrogen.core.infrastructure.api.R;
import com.hydrogen.core.system.dto.LoginRequest;
import com.hydrogen.core.system.dto.LoginResponse;
import com.hydrogen.core.system.dto.UserProfile;
import com.hydrogen.core.system.dto.ChangePasswordRequest;
import com.hydrogen.core.system.annotation.OperationAudit;
import com.hydrogen.core.system.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public R<LoginResponse> login(@Valid @RequestBody LoginRequest request, HttpServletRequest servletRequest) {
        return R.ok("登录成功", authService.login(request, servletRequest));
    }

    @PostMapping("/logout")
    public R<Void> logout(HttpServletRequest request) {
        authService.logout(request);
        return R.ok();
    }

    @GetMapping("/profile")
    public R<UserProfile> currentUser() {
        return R.ok(authService.currentProfile());
    }

    @PutMapping("/password")
    @OperationAudit(module = "身份认证", action = "修改本人密码")
    public R<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        authService.changePassword(request);
        return R.ok();
    }
}
