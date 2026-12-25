package com.hydrogen.core.system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateRoleRequest(
        /** 角色名称。 */
        @NotBlank(message = "角色名称不能为空")
        @Size(max = 64, message = "角色名称不能超过64个字符")
        String roleName,
        /** 角色描述。 */
        @Size(max = 255, message = "角色描述不能超过255个字符")
        String description) {
}
