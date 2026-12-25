package com.hydrogen.core.system.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.hydrogen.core.infrastructure.api.PageQuery;
import com.hydrogen.core.infrastructure.api.PageResult;
import com.hydrogen.core.infrastructure.api.R;
import com.hydrogen.core.system.annotation.OperationAudit;
import com.hydrogen.core.system.constant.SystemPermissionCodes;
import com.hydrogen.core.system.dto.CreateRoleRequest;
import com.hydrogen.core.system.dto.CreateUserRequest;
import com.hydrogen.core.system.dto.IdListRequest;
import com.hydrogen.core.system.dto.PermissionView;
import com.hydrogen.core.system.dto.OnlineUserView;
import com.hydrogen.core.system.dto.ResetPasswordRequest;
import com.hydrogen.core.system.dto.RoleView;
import com.hydrogen.core.system.dto.UpdateRoleRequest;
import com.hydrogen.core.system.dto.UpdateStatusRequest;
import com.hydrogen.core.system.dto.UpdateUserRequest;
import com.hydrogen.core.system.dto.UserView;
import com.hydrogen.core.system.service.SystemAccessService;
import com.hydrogen.core.system.service.OnlineUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/system")
@RequiredArgsConstructor
public class SystemAccessController {

    private final SystemAccessService systemAccessService;
    private final OnlineUserService onlineUserService;

    @GetMapping("/users")
    @SaCheckPermission(SystemPermissionCodes.USER_LIST)
    public R<PageResult<UserView>> users(
            @RequestParam(required = false) Integer pageNo,
            @RequestParam(required = false) Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status) {
        return R.ok(systemAccessService.listUsers(PageQuery.of(pageNo, pageSize), keyword, status));
    }

    @PostMapping("/users")
    @SaCheckPermission(SystemPermissionCodes.USER_CREATE)
    @OperationAudit(module = "用户管理", action = "新增用户", resourceType = "USER")
    public R<Map<String, String>> createUser(@Valid @RequestBody CreateUserRequest request) {
        return R.ok("创建成功", Map.of("id", systemAccessService.createUser(request)));
    }

    @PutMapping("/users/{userId}")
    @SaCheckPermission(SystemPermissionCodes.USER_UPDATE)
    @OperationAudit(module = "用户管理", action = "修改用户", resourceType = "USER", resourceId = "#userId")
    public R<Void> updateUser(@PathVariable String userId, @Valid @RequestBody UpdateUserRequest request) {
        systemAccessService.updateUser(userId, request);
        return R.ok();
    }

    @PutMapping("/users/{userId}/status")
    @SaCheckPermission(SystemPermissionCodes.USER_UPDATE)
    @OperationAudit(module = "用户管理", action = "修改用户状态", resourceType = "USER", resourceId = "#userId")
    public R<Void> updateUserStatus(@PathVariable String userId, @Valid @RequestBody UpdateStatusRequest request) {
        systemAccessService.updateUserStatus(userId, request.status());
        return R.ok();
    }

    @PutMapping("/users/{userId}/password/reset")
    @SaCheckPermission(SystemPermissionCodes.USER_RESET_PASSWORD)
    @OperationAudit(module = "用户管理", action = "重置用户密码", resourceType = "USER", resourceId = "#userId")
    public R<Void> resetPassword(@PathVariable String userId, @Valid @RequestBody ResetPasswordRequest request) {
        systemAccessService.resetPassword(userId, request.password());
        return R.ok();
    }

    @PutMapping("/users/{userId}/roles")
    @SaCheckPermission(SystemPermissionCodes.USER_ASSIGN_ROLE)
    @OperationAudit(module = "用户管理", action = "分配用户角色", resourceType = "USER", resourceId = "#userId")
    public R<Void> assignUserRoles(@PathVariable String userId, @Valid @RequestBody IdListRequest request) {
        systemAccessService.replaceUserRoles(userId, request.ids());
        return R.ok();
    }

    @DeleteMapping("/users/{userId}")
    @SaCheckPermission(SystemPermissionCodes.USER_DELETE)
    @OperationAudit(module = "用户管理", action = "删除用户", resourceType = "USER", resourceId = "#userId")
    public R<Void> deleteUser(@PathVariable String userId) {
        systemAccessService.deleteUser(userId);
        return R.ok();
    }

    @GetMapping("/roles")
    @SaCheckPermission(SystemPermissionCodes.ROLE_LIST)
    public R<PageResult<RoleView>> roles(
            @RequestParam(required = false) Integer pageNo,
            @RequestParam(required = false) Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status) {
        return R.ok(systemAccessService.listRoles(PageQuery.of(pageNo, pageSize), keyword, status));
    }

    @PostMapping("/roles")
    @SaCheckPermission(SystemPermissionCodes.ROLE_CREATE)
    @OperationAudit(module = "角色权限", action = "新增角色", resourceType = "ROLE")
    public R<Map<String, String>> createRole(@Valid @RequestBody CreateRoleRequest request) {
        return R.ok("创建成功", Map.of("id", systemAccessService.createRole(request)));
    }

    @PutMapping("/roles/{roleId}")
    @SaCheckPermission(SystemPermissionCodes.ROLE_UPDATE)
    @OperationAudit(module = "角色权限", action = "修改角色", resourceType = "ROLE", resourceId = "#roleId")
    public R<Void> updateRole(@PathVariable String roleId, @Valid @RequestBody UpdateRoleRequest request) {
        systemAccessService.updateRole(roleId, request);
        return R.ok();
    }

    @PutMapping("/roles/{roleId}/status")
    @SaCheckPermission(SystemPermissionCodes.ROLE_UPDATE)
    @OperationAudit(module = "角色权限", action = "修改角色状态", resourceType = "ROLE", resourceId = "#roleId")
    public R<Void> updateRoleStatus(@PathVariable String roleId, @Valid @RequestBody UpdateStatusRequest request) {
        systemAccessService.updateRoleStatus(roleId, request.status());
        return R.ok();
    }

    @PutMapping("/roles/{roleId}/permissions")
    @SaCheckPermission(SystemPermissionCodes.ROLE_ASSIGN_PERMISSION)
    @OperationAudit(module = "角色权限", action = "配置角色权限", resourceType = "ROLE", resourceId = "#roleId")
    public R<Void> assignRolePermissions(@PathVariable String roleId, @Valid @RequestBody IdListRequest request) {
        systemAccessService.replaceRolePermissions(roleId, request.ids());
        return R.ok();
    }

    @DeleteMapping("/roles/{roleId}")
    @SaCheckPermission(SystemPermissionCodes.ROLE_DELETE)
    @OperationAudit(module = "角色权限", action = "删除角色", resourceType = "ROLE", resourceId = "#roleId")
    public R<Void> deleteRole(@PathVariable String roleId) {
        systemAccessService.deleteRole(roleId);
        return R.ok();
    }

    @GetMapping("/permissions")
    @SaCheckPermission(SystemPermissionCodes.PERMISSION_LIST)
    public R<List<PermissionView>> permissions() {
        return R.ok(systemAccessService.listPermissions());
    }

    @GetMapping("/online-users")
    @SaCheckPermission(SystemPermissionCodes.ONLINE_USER_LIST)
    public R<PageResult<OnlineUserView>> onlineUsers(
            @RequestParam(required = false) Integer pageNo,
            @RequestParam(required = false) Integer pageSize,
            @RequestParam(required = false) String keyword) {
        return R.ok(onlineUserService.list(PageQuery.of(pageNo, pageSize), keyword));
    }

    @DeleteMapping("/online-users/{userId}")
    @SaCheckPermission(SystemPermissionCodes.ONLINE_USER_KICKOUT)
    @OperationAudit(module = "会话管理", action = "强制用户下线", resourceType = "USER", resourceId = "#userId")
    public R<Void> kickout(@PathVariable String userId) {
        onlineUserService.kickout(userId);
        return R.ok();
    }
}
