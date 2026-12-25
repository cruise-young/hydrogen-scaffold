package com.hydrogen.core.system.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.hydrogen.core.infrastructure.api.ErrorCode;
import com.hydrogen.core.infrastructure.exception.CommonException;
import com.hydrogen.core.infrastructure.monitoring.SystemMetrics;
import com.hydrogen.core.system.dto.ChangePasswordRequest;
import com.hydrogen.core.system.dto.LoginRequest;
import com.hydrogen.core.system.dto.LoginResponse;
import com.hydrogen.core.system.dto.UserProfile;
import com.hydrogen.core.system.entity.SysUserEntity;
import com.hydrogen.core.system.repository.SysUserRepository;
import com.hydrogen.core.system.service.AuditService;
import com.hydrogen.core.system.service.AuthService;
import com.hydrogen.core.system.service.LoginAttemptService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/** 使用 Sa-Token 和通用用户仓储实现认证应用服务。 */
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final SysUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;
    private final LoginAttemptService loginAttemptService;
    private final SystemMetrics systemMetrics;

    @Value("${app.ui.role-permission-visible:false}")
    private boolean rolePermissionModuleVisible;

    @Value("${app.ui.theme-settings-visible:false}")
    private boolean themeSettingsVisible;

    @Value("${app.ui.default-theme-color:#008a66}")
    private String defaultThemeColor;

    @Override
    public LoginResponse login(LoginRequest request, HttpServletRequest servletRequest) {
        String username = request.username().trim();
        try {
            loginAttemptService.assertAllowed(username);
        } catch (CommonException exception) {
            auditService.recordSecurity(username, "账号临时锁定期间尝试登录", false, servletRequest);
            throw exception;
        }
        SysUserEntity user = userRepository.findByUsername(username);

        if (user == null || !"ENABLED".equals(user.getStatus())
                || !passwordEncoder.matches(request.password(), user.getPassword())) {
            systemMetrics.recordLoginFailure();
            boolean locked = loginAttemptService.recordFailure(username);
            auditService.recordLogin(username, false, "账号或密码错误，或账号已停用", servletRequest);
            if (locked) {
                systemMetrics.recordAccountLock();
                auditService.recordSecurity(username, "登录失败次数过多，账号临时锁定", false, servletRequest);
                throw CommonException.instance(ErrorCode.LOGIN_LOCKED);
            }
            throw CommonException.instance(ErrorCode.LOGIN_FAILED);
        }

        loginAttemptService.clear(username);
        StpUtil.login(user.getId());
        user.setLastLoginTime(LocalDateTime.now());
        userRepository.updateById(user);
        auditService.recordLogin(username, true, "登录成功", servletRequest);

        UserProfile profile = profile(user);
        return new LoginResponse(
                StpUtil.getTokenName(),
                StpUtil.getTokenValue(),
                profile
        );
    }

    @Override
    public UserProfile currentProfile() {
        String userId = StpUtil.getLoginIdAsString();
        SysUserEntity user = userRepository.getById(userId);
        if (user == null || !"ENABLED".equals(user.getStatus())) {
            StpUtil.logout();
            throw CommonException.instance(ErrorCode.UNAUTHORIZED);
        }
        return profile(user);
    }

    @Override
    public void logout(HttpServletRequest request) {
        String username = "unknown";
        if (StpUtil.isLogin()) {
            SysUserEntity user = userRepository.getById(StpUtil.getLoginIdAsString());
            if (user != null) {
                username = user.getUsername();
            }
        }
        auditService.recordLogin(username, true, "退出登录", request);
        StpUtil.logout();
    }

    @Override
    public void changePassword(ChangePasswordRequest request) {
        String userId = StpUtil.getLoginIdAsString();
        SysUserEntity user = userRepository.getById(userId);
        if (user == null || !passwordEncoder.matches(request.oldPassword(), user.getPassword())) {
            throw CommonException.instance(ErrorCode.OLD_PASSWORD_INCORRECT);
        }
        user.setPassword(passwordEncoder.encode(request.newPassword()));
        userRepository.updateById(user);
        StpUtil.kickout(userId);
    }

    private UserProfile profile(SysUserEntity user) {
        return new UserProfile(
                user.getId(),
                user.getUsername(),
                user.getRealName(),
                userRepository.findRoleCodes(user.getId()),
                userRepository.findPermissionCodes(user.getId()),
                rolePermissionModuleVisible,
                themeSettingsVisible,
                defaultThemeColor
        );
    }
}
