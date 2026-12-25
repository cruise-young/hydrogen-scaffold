package com.hydrogen.core.system.dto;

import java.util.List;

public record UserProfile(
        /** 用户ID。 */
        String id,
        /** 登录账号。 */
        String username,
        /** 真实姓名。 */
        String realName,
        /** 已拥有的角色编码列表。 */
        List<String> roles,
        /** 已拥有的权限编码列表。 */
        List<String> permissions,
        /** 是否在管理端显示角色权限模块。 */
        boolean rolePermissionModuleVisible,
        /** 是否在管理端显示主题色配置入口。 */
        boolean themeSettingsVisible,
        /** 管理端默认主题色。 */
        String defaultThemeColor
) {
}
