package com.hydrogen.core.system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateUserRequest(
        /** 显示姓名。 */
        @NotBlank(message = "姓名不能为空")
        @Size(max = 40, message = "姓名不能超过40个字符")
        String realName) {
}
