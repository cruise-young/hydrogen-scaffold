package com.hydrogen.core.system.dto;

public record PermissionView(
        /** 权限ID。 */
        String id,
        /** 权限编码。 */
        String permissionCode,
        /** 权限名称。 */
        String permissionName,
        /** 所属模块。 */
        String moduleName,
        /** 权限描述。 */
        String description
) {
}
