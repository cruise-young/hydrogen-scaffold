package com.hydrogen.core.system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        /** 登录账号。 */
        @NotBlank(message = "账号不能为空")
        @Size(max = 64, message = "账号不能超过64个字符")
        String username,
        /** 登录密码。 */
        @NotBlank(message = "密码不能为空")
        @Size(max = 64, message = "密码不能超过64个字符")
        String password
) {
}
