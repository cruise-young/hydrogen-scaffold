package com.hydrogen.core.system.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.hydrogen.core.infrastructure.api.ErrorCode;
import com.hydrogen.core.infrastructure.api.PageQuery;
import com.hydrogen.core.infrastructure.api.PageResult;
import com.hydrogen.core.infrastructure.exception.CommonException;
import com.hydrogen.core.infrastructure.id.IdGenerator;
import com.hydrogen.core.system.dto.CreateRoleRequest;
import com.hydrogen.core.system.dto.CreateUserRequest;
import com.hydrogen.core.system.dto.PermissionView;
import com.hydrogen.core.system.dto.RoleView;
import com.hydrogen.core.system.dto.UpdateRoleRequest;
import com.hydrogen.core.system.dto.UpdateUserRequest;
import com.hydrogen.core.system.dto.UserView;
import com.hydrogen.core.system.entity.SysPermissionEntity;
import com.hydrogen.core.system.entity.SysRoleEntity;
import com.hydrogen.core.system.entity.SysRolePermissionEntity;
import com.hydrogen.core.system.entity.SysUserEntity;
import com.hydrogen.core.system.entity.SysUserRoleEntity;
import com.hydrogen.core.system.repository.SysPermissionRepository;
import com.hydrogen.core.system.repository.SysRolePermissionRepository;
import com.hydrogen.core.system.repository.SysRoleRepository;
import com.hydrogen.core.system.repository.SysUserRepository;
import com.hydrogen.core.system.repository.SysUserRoleRepository;
import com.hydrogen.core.system.service.SystemAccessService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** 编排用户、角色和权限仓储，并维护权限变化后的会话一致性。 */
@Service
@RequiredArgsConstructor
public class SystemAccessServiceImpl implements SystemAccessService {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final SysUserRepository userRepository;
    private final SysRoleRepository roleRepository;
    private final SysPermissionRepository permissionRepository;
    private final SysUserRoleRepository userRoleRepository;
    private final SysRolePermissionRepository rolePermissionRepository;
    private final IdGenerator idGenerator;
    private final PasswordEncoder passwordEncoder;

    @Override
    public PageResult<UserView> listUsers(PageQuery pageQuery, String keyword, String status) {
        return PageResult.from(userRepository.findPage(pageQuery, trimToNull(keyword), trimToNull(status)), this::toUserView);
    }

    @Override
    @Transactional
    public String createUser(CreateUserRequest request) {
        String username = request.username().trim();
        if (userRepository.existsByUsername(username)) {
            throw CommonException.instance(ErrorCode.ACCOUNT_ALREADY_EXISTS);
        }
        List<String> roleIds = distinctIds(request.roleIds());
        validateRoles(roleIds);

        SysUserEntity user = new SysUserEntity();
        user.setId(idGenerator.nextId());
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRealName(request.realName().trim());
        user.setStatus("ENABLED");
        try {
            userRepository.save(user);
        } catch (DuplicateKeyException exception) {
            throw CommonException.instance(ErrorCode.ACCOUNT_ALREADY_EXISTS);
        }
        saveUserRoles(user.getId(), roleIds);
        return user.getId();
    }

    @Override
    public void updateUser(String userId, UpdateUserRequest request) {
        SysUserEntity user = requireUser(userId);
        user.setRealName(request.realName().trim());
        userRepository.updateById(user);
    }

    @Override
    public void updateUserStatus(String userId, String status) {
        SysUserEntity user = requireUser(userId);
        user.setStatus(status);
        userRepository.updateById(user);
        if ("DISABLED".equals(status)) {
            kickoutAfterCommit(List.of(userId));
        }
    }

    @Override
    @Transactional
    public void deleteUser(String userId) {
        requireUser(userId);
        userRoleRepository.removeByUserId(userId);
        userRepository.removeById(userId);
        kickoutAfterCommit(List.of(userId));
    }

    @Override
    public void resetPassword(String userId, String password) {
        SysUserEntity user = requireUser(userId);
        user.setPassword(passwordEncoder.encode(password));
        userRepository.updateById(user);
        kickoutAfterCommit(List.of(userId));
    }

    @Override
    public PageResult<RoleView> listRoles(PageQuery pageQuery, String keyword, String status) {
        return PageResult.from(roleRepository.findPage(pageQuery, trimToNull(keyword), trimToNull(status)), this::toRoleView);
    }

    @Override
    @Transactional
    public String createRole(CreateRoleRequest request) {
        String roleCode = request.roleCode().trim();
        if (roleRepository.existsByCode(roleCode)) {
            throw CommonException.instance(ErrorCode.ROLE_CODE_ALREADY_EXISTS);
        }
        SysRoleEntity role = new SysRoleEntity();
        role.setId(idGenerator.nextId());
        role.setRoleCode(roleCode);
        role.setRoleName(request.roleName().trim());
        role.setDescription(trimToNull(request.description()));
        role.setStatus("ENABLED");
        role.setBuiltIn(0);
        try {
            roleRepository.save(role);
        } catch (DuplicateKeyException exception) {
            throw CommonException.instance(ErrorCode.ROLE_CODE_ALREADY_EXISTS);
        }
        return role.getId();
    }

    @Override
    public void updateRole(String roleId, UpdateRoleRequest request) {
        SysRoleEntity role = requireRole(roleId);
        role.setRoleName(request.roleName().trim());
        role.setDescription(trimToNull(request.description()));
        roleRepository.updateById(role);
    }

    @Override
    public void updateRoleStatus(String roleId, String status) {
        SysRoleEntity role = requireMutableRole(roleId);
        role.setStatus(status);
        roleRepository.updateById(role);
        if ("DISABLED".equals(status)) {
            kickoutAfterCommit(userRoleRepository.findUserIdsByRoleId(roleId));
        }
    }

    @Override
    @Transactional
    public void deleteRole(String roleId) {
        SysRoleEntity role = requireMutableRole(roleId);
        if (userRoleRepository.existsByRoleId(roleId)) {
            throw CommonException.instance(ErrorCode.ROLE_IN_USE);
        }
        rolePermissionRepository.removeByRoleId(role.getId());
        roleRepository.removeById(role.getId());
    }

    @Override
    public List<PermissionView> listPermissions() {
        return permissionRepository.findEnabled().stream()
                .map(permission -> new PermissionView(
                        permission.getId(), permission.getPermissionCode(), permission.getPermissionName(),
                        permission.getModuleName(), permission.getDescription()))
                .toList();
    }

    @Override
    @Transactional
    public void replaceUserRoles(String userId, List<String> roleIds) {
        requireUser(userId);
        List<String> ids = distinctIds(roleIds);
        validateRoles(ids);
        userRoleRepository.removeByUserId(userId);
        saveUserRoles(userId, ids);
        kickoutAfterCommit(List.of(userId));
    }

    @Override
    @Transactional
    public void replaceRolePermissions(String roleId, List<String> permissionIds) {
        requireRole(roleId);
        List<String> affectedUserIds = userRoleRepository.findUserIdsByRoleId(roleId);
        List<String> ids = distinctIds(permissionIds);
        for (String permissionId : ids) {
            if (permissionRepository.getById(permissionId) == null) {
                throw CommonException.instance(ErrorCode.PERMISSION_NOT_FOUND);
            }
        }
        rolePermissionRepository.removeByRoleId(roleId);
        for (String permissionId : ids) {
            SysRolePermissionEntity relation = new SysRolePermissionEntity();
            relation.setId(idGenerator.nextId());
            relation.setRoleId(roleId);
            relation.setPermissionId(permissionId);
            rolePermissionRepository.save(relation);
        }
        kickoutAfterCommit(affectedUserIds);
    }

    private void saveUserRoles(String userId, List<String> roleIds) {
        for (String roleId : roleIds) {
            SysUserRoleEntity relation = new SysUserRoleEntity();
            relation.setId(idGenerator.nextId());
            relation.setUserId(userId);
            relation.setRoleId(roleId);
            userRoleRepository.save(relation);
        }
    }

    private void validateRoles(List<String> roleIds) {
        for (String roleId : roleIds) {
            SysRoleEntity role = requireRole(roleId);
            if (!"ENABLED".equals(role.getStatus())) {
                throw CommonException.instance(ErrorCode.CONFLICT, "不能分配已停用的角色");
            }
        }
    }

    private List<String> distinctIds(List<String> ids) {
        if (ids == null) {
            return List.of();
        }
        return ids.stream().filter(id -> id != null && !id.isBlank()).map(String::trim).distinct().toList();
    }

    private UserView toUserView(SysUserEntity user) {
        return new UserView(user.getId(), user.getUsername(), user.getRealName(), user.getStatus(),
                userRepository.findRoleCodes(user.getId()), format(user.getLastLoginTime()), format(user.getCreateTime()));
    }

    private RoleView toRoleView(SysRoleEntity role) {
        return new RoleView(role.getId(), role.getRoleCode(), role.getRoleName(), role.getDescription(), role.getStatus(),
                Integer.valueOf(1).equals(role.getBuiltIn()),
                rolePermissionRepository.findPermissionIdsByRoleId(role.getId()));
    }

    private SysUserEntity requireUser(String userId) {
        SysUserEntity user = userRepository.getById(userId);
        if (user == null) {
            throw CommonException.instance(ErrorCode.USER_NOT_FOUND);
        }
        return user;
    }

    private SysRoleEntity requireRole(String roleId) {
        SysRoleEntity role = roleRepository.getById(roleId);
        if (role == null) {
            throw CommonException.instance(ErrorCode.ROLE_NOT_FOUND);
        }
        return role;
    }

    private SysRoleEntity requireMutableRole(String roleId) {
        SysRoleEntity role = requireRole(roleId);
        if (Integer.valueOf(1).equals(role.getBuiltIn())) {
            throw CommonException.instance(ErrorCode.BUILT_IN_ROLE_IMMUTABLE);
        }
        return role;
    }

    private void kickoutAfterCommit(List<String> userIds) {
        Runnable action = () -> userIds.stream().distinct().forEach(userId -> {
            try {
                StpUtil.kickout(userId);
            } catch (RuntimeException ignored) {
                // 会话已过期不影响数据变更。
            }
        });
        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    action.run();
                }
            });
        } else {
            action.run();
        }
    }

    private String format(LocalDateTime dateTime) {
        return dateTime == null ? null : dateTime.format(DATE_TIME_FORMATTER);
    }

    private String trimToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
