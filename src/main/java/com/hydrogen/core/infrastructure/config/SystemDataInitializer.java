package com.hydrogen.core.infrastructure.config;

import com.hydrogen.core.infrastructure.id.IdGenerator;
import com.hydrogen.core.system.entity.SysPermissionEntity;
import com.hydrogen.core.system.entity.SysRoleEntity;
import com.hydrogen.core.system.entity.SysRolePermissionEntity;
import com.hydrogen.core.system.entity.SysUserEntity;
import com.hydrogen.core.system.entity.SysUserRoleEntity;
import com.hydrogen.core.system.model.PermissionDefinition;
import com.hydrogen.core.system.model.SystemPermissionCatalog;
import com.hydrogen.core.system.repository.SysPermissionRepository;
import com.hydrogen.core.system.repository.SysRolePermissionRepository;
import com.hydrogen.core.system.repository.SysRoleRepository;
import com.hydrogen.core.system.repository.SysUserRepository;
import com.hydrogen.core.system.repository.SysUserRoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app.bootstrap", name = "enabled", havingValue = "true")
public class SystemDataInitializer implements ApplicationRunner {

    private static final String SUPER_ADMIN_ROLE_CODE = "super_admin";

    private final SysUserRepository userRepository;
    private final SysRoleRepository roleRepository;
    private final SysPermissionRepository permissionRepository;
    private final SysUserRoleRepository userRoleRepository;
    private final SysRolePermissionRepository rolePermissionRepository;
    private final IdGenerator idGenerator;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.bootstrap.admin-username:admin}")
    private String adminUsername;

    @Value("${app.bootstrap.admin-password:}")
    private String adminPassword;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        List<SysPermissionEntity> permissions = synchronizePermissions();
        SysRoleEntity superAdminRole = ensureSuperAdminRole();
        assignMissingPermissions(superAdminRole, permissions);
        ensureBootstrapUser(superAdminRole);
    }

    private List<SysPermissionEntity> synchronizePermissions() {
        List<SysPermissionEntity> permissions = new ArrayList<>();
        for (PermissionDefinition definition : SystemPermissionCatalog.definitions()) {
            SysPermissionEntity permission = permissionRepository.findByCode(definition.code());
            if (permission == null) {
                permission = new SysPermissionEntity();
                permission.setId(idGenerator.nextId());
                permission.setPermissionCode(definition.code());
                permission.setStatus("ENABLED");
            }
            permission.setPermissionName(definition.name());
            permission.setModuleName(definition.module());
            permission.setDescription(definition.description());
            permissionRepository.saveOrUpdate(permission);
            permissions.add(permission);
        }
        return permissions;
    }

    private SysRoleEntity ensureSuperAdminRole() {
        SysRoleEntity role = roleRepository.findByCode(SUPER_ADMIN_ROLE_CODE);
        if (role == null) {
            role = new SysRoleEntity();
            role.setId(idGenerator.nextId());
            role.setRoleCode(SUPER_ADMIN_ROLE_CODE);
        }
        role.setRoleName("超级管理员");
        role.setDescription("脚手架内置全部权限角色");
        role.setStatus("ENABLED");
        role.setBuiltIn(1);
        roleRepository.saveOrUpdate(role);
        return role;
    }

    private void assignMissingPermissions(SysRoleEntity role, List<SysPermissionEntity> permissions) {
        for (SysPermissionEntity permission : permissions) {
            if (rolePermissionRepository.existsByRoleIdAndPermissionId(role.getId(), permission.getId())) {
                continue;
            }
            SysRolePermissionEntity relation = new SysRolePermissionEntity();
            relation.setId(idGenerator.nextId());
            relation.setRoleId(role.getId());
            relation.setPermissionId(permission.getId());
            rolePermissionRepository.save(relation);
        }
    }

    private void ensureBootstrapUser(SysRoleEntity role) {
        SysUserEntity user = userRepository.findByUsername(adminUsername.trim());
        if (user == null) {
            if (adminPassword == null || adminPassword.length() < 8) {
                throw new IllegalStateException("首次初始化必须配置至少8位的 app.bootstrap.admin-password");
            }
            user = new SysUserEntity();
            user.setId(idGenerator.nextId());
            user.setUsername(adminUsername.trim());
            user.setPassword(passwordEncoder.encode(adminPassword));
            user.setRealName("系统管理员");
            user.setStatus("ENABLED");
            userRepository.save(user);
        }
        List<String> roleIds = userRepository.findRoleCodes(user.getId()).contains(SUPER_ADMIN_ROLE_CODE)
                ? List.of()
                : List.of(role.getId());
        for (String roleId : roleIds) {
            SysUserRoleEntity relation = new SysUserRoleEntity();
            relation.setId(idGenerator.nextId());
            relation.setUserId(user.getId());
            relation.setRoleId(roleId);
            userRoleRepository.save(relation);
        }
    }
}
