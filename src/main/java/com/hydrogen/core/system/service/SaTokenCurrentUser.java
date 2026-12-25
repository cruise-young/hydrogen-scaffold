package com.hydrogen.core.system.service;

import cn.dev33.satoken.stp.StpUtil;
import com.hydrogen.core.infrastructure.api.ErrorCode;
import com.hydrogen.core.infrastructure.exception.CommonException;
import com.hydrogen.core.system.entity.SysUserEntity;
import com.hydrogen.core.system.repository.SysUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SaTokenCurrentUser implements CurrentUser {

    private final SysUserRepository userRepository;

    @Override
    public String id() {
        return StpUtil.getLoginIdAsString();
    }

    @Override
    public String username() {
        SysUserEntity user = userRepository.getById(id());
        if (user == null) {
            throw CommonException.instance(ErrorCode.UNAUTHORIZED);
        }
        return user.getUsername();
    }

    @Override
    public boolean hasPermission(String permission) {
        return StpUtil.hasPermission(permission);
    }
}
