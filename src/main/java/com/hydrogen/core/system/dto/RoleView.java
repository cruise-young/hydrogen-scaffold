package com.hydrogen.core.system.dto;

import java.util.List;

public record RoleView(
        /** 角色ID。 */
        String id,
        /** 角色编码。 */
        String roleCode,
        /** 角色名称。 */
        String roleName,
        /** 角色描述。 */
        String description,
        /** 状态。 */
        String status,
        /** 是否为系统内置角色。 */
        boolean builtIn,
        /** 已关联的权限ID列表。 */
        List<String> permissionIds
) {
}
