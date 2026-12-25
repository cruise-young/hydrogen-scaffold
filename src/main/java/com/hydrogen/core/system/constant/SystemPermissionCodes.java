package com.hydrogen.core.system.constant;

/** 系统模块权限编码，业务模块通过自己的常量类扩展权限。 */
public final class SystemPermissionCodes {

    public static final String USER_LIST = "system:user:list";
    public static final String USER_CREATE = "system:user:create";
    public static final String USER_UPDATE = "system:user:update";
    public static final String USER_DELETE = "system:user:delete";
    public static final String USER_RESET_PASSWORD = "system:user:reset-password";
    public static final String USER_ASSIGN_ROLE = "system:user:assign-role";
    public static final String ROLE_LIST = "system:role:list";
    public static final String ROLE_CREATE = "system:role:create";
    public static final String ROLE_UPDATE = "system:role:update";
    public static final String ROLE_DELETE = "system:role:delete";
    public static final String ROLE_ASSIGN_PERMISSION = "system:role:assign-permission";
    public static final String PERMISSION_LIST = "system:permission:list";
    public static final String ONLINE_USER_LIST = "system:online-user:list";
    public static final String ONLINE_USER_KICKOUT = "system:online-user:kickout";
    public static final String AUDIT_LOG_LIST = "audit:log:list";
    public static final String AUDIT_LOG_EXPORT = "audit:log:export";

    private SystemPermissionCodes() {
    }
}
