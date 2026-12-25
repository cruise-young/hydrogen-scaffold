package com.hydrogen.core.system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequest(
        /** 当前登录密码。 */
        @NotBlank(message = "原密码不能为空")
        @Size(max = 64, message = "原密码不能超过64个字符") String oldPassword,
        /** 要设置的新密码。 */
        @NotBlank(message = "新密码不能为空")
        @Size(min = 8, max = 64, message = "新密码长度必须为8到64个字符") String newPassword) {
}
