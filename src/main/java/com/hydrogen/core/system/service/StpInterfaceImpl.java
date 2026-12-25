package com.hydrogen.core.system.service;

import cn.dev33.satoken.stp.StpInterface;
import com.hydrogen.core.system.repository.SysUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class StpInterfaceImpl implements StpInterface {

    private final SysUserRepository userRepository;

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        return userRepository.findPermissionCodes(String.valueOf(loginId));
    }

    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        return userRepository.findRoleCodes(String.valueOf(loginId));
    }
}
