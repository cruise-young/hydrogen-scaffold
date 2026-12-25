package com.hydrogen.core.system.service;

import com.hydrogen.core.infrastructure.api.PageQuery;
import com.hydrogen.core.infrastructure.api.PageResult;
import com.hydrogen.core.system.dto.CreateRoleRequest;
import com.hydrogen.core.system.dto.CreateUserRequest;
import com.hydrogen.core.system.dto.PermissionView;
import com.hydrogen.core.system.dto.RoleView;
import com.hydrogen.core.system.dto.UpdateRoleRequest;
import com.hydrogen.core.system.dto.UpdateUserRequest;
import com.hydrogen.core.system.dto.UserView;

import java.util.List;

/** 定义用户、角色与权限管理的应用服务边界。 */
public interface SystemAccessService {

    PageResult<UserView> listUsers(PageQuery pageQuery, String keyword, String status);

    String createUser(CreateUserRequest request);

    void updateUser(String userId, UpdateUserRequest request);

    void updateUserStatus(String userId, String status);

    void deleteUser(String userId);

    void resetPassword(String userId, String password);

    PageResult<RoleView> listRoles(PageQuery pageQuery, String keyword, String status);

    String createRole(CreateRoleRequest request);

    void updateRole(String roleId, UpdateRoleRequest request);

    void updateRoleStatus(String roleId, String status);

    void deleteRole(String roleId);

    List<PermissionView> listPermissions();

    void replaceUserRoles(String userId, List<String> roleIds);

    void replaceRolePermissions(String roleId, List<String> permissionIds);
}
