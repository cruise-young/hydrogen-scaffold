package com.hydrogen.core.system.dto;

public record OnlineUserView(
        /** 用户ID。 */
        String userId,
        /** 登录账号。 */
        String username,
        /** 显示姓名。 */
        String realName,
        /** 当前有效会话数。 */
        long sessionCount,
        /** 最近登录时间。 */
        String lastLoginTime) {
}
