package com.hydrogen.core.system.service;

import com.hydrogen.core.system.dto.ChangePasswordRequest;
import com.hydrogen.core.system.dto.LoginRequest;
import com.hydrogen.core.system.dto.LoginResponse;
import com.hydrogen.core.system.dto.UserProfile;
import jakarta.servlet.http.HttpServletRequest;

/** 定义登录、退出、当前用户资料和密码维护能力。 */
public interface AuthService {

    LoginResponse login(LoginRequest request, HttpServletRequest servletRequest);

    UserProfile currentProfile();

    void logout(HttpServletRequest request);

    void changePassword(ChangePasswordRequest request);
}
