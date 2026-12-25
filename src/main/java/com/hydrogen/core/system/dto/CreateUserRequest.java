package com.hydrogen.core.system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreateUserRequest(
        /** 登录账号。 */
        @NotBlank(message = "账号不能为空")
        @Size(max = 64, message = "账号不能超过64个字符")
        String username,

        /** 初始登录密码。 */
        @NotBlank(message = "密码不能为空")
        @Size(min = 8, max = 64, message = "密码长度必须为8到64个字符")
        String password,

        /** 真实姓名。 */
        @NotBlank(message = "姓名不能为空")
        @Size(max = 40, message = "姓名不能超过40个字符")
        String realName,

        /** 要绑定的角色ID列表。 */
        List<String> roleIds
) {
}
