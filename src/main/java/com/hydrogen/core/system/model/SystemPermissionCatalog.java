package com.hydrogen.core.system.model;

import com.hydrogen.core.system.constant.SystemPermissionCodes;

import java.util.List;

/** 脚手架自带的系统权限目录。 */
public final class SystemPermissionCatalog {

    private static final List<PermissionDefinition> DEFINITIONS = List.of(
            permission(SystemPermissionCodes.USER_LIST, "查看用户", "用户管理"),
            permission(SystemPermissionCodes.USER_CREATE, "新增用户", "用户管理"),
            permission(SystemPermissionCodes.USER_UPDATE, "修改用户", "用户管理"),
            permission(SystemPermissionCodes.USER_DELETE, "删除用户", "用户管理"),
            permission(SystemPermissionCodes.USER_RESET_PASSWORD, "重置密码", "用户管理"),
            permission(SystemPermissionCodes.USER_ASSIGN_ROLE, "分配用户角色", "用户管理"),
            permission(SystemPermissionCodes.ROLE_LIST, "查看角色", "角色权限"),
            permission(SystemPermissionCodes.ROLE_CREATE, "新增角色", "角色权限"),
            permission(SystemPermissionCodes.ROLE_UPDATE, "修改角色", "角色权限"),
            permission(SystemPermissionCodes.ROLE_DELETE, "删除角色", "角色权限"),
            permission(SystemPermissionCodes.ROLE_ASSIGN_PERMISSION, "配置角色权限", "角色权限"),
            permission(SystemPermissionCodes.PERMISSION_LIST, "查看权限", "角色权限"),
            permission(SystemPermissionCodes.ONLINE_USER_LIST, "查看在线用户", "会话管理"),
            permission(SystemPermissionCodes.ONLINE_USER_KICKOUT, "强制用户下线", "会话管理"),
            permission(SystemPermissionCodes.AUDIT_LOG_LIST, "查看审计日志", "审计管理"),
            permission(SystemPermissionCodes.AUDIT_LOG_EXPORT, "导出审计日志", "审计管理")
    );

    private SystemPermissionCatalog() {
    }

    public static List<PermissionDefinition> definitions() {
        return DEFINITIONS;
    }

    private static PermissionDefinition permission(String code, String name, String module) {
        return new PermissionDefinition(code, name, module, name);
    }
}
