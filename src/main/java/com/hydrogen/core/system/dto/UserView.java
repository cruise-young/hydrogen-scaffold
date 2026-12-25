package com.hydrogen.core.system.dto;

import java.util.List;

public record UserView(
        /** 用户ID。 */
        String id,
        /** 登录账号。 */
        String username,
        /** 真实姓名。 */
        String realName,
        /** 状态。 */
        String status,
        /** 已绑定的角色编码列表。 */
        List<String> roles,
        /** 最后登录时间。 */
        String lastLoginTime,
        /** 创建时间。 */
        String createTime
) {
}
