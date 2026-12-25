package com.hydrogen.core.system.dto;

public record LoginResponse(
        /** Sa-Token请求头名称。 */
        String tokenName,
        /** Sa-Token令牌值。 */
        String tokenValue,
        /** 当前登录用户信息。 */
        UserProfile user
) {
}
