package com.hydrogen.core.system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ResetPasswordRequest(
        /** 新登录密码。 */
        @NotBlank(message = "新密码不能为空")
        @Size(min = 8, max = 64, message = "密码长度必须为8到64个字符")
        String password
) {
}
