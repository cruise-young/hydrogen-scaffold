package com.hydrogen.core.system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateRoleRequest(
        /** 角色编码。 */
        @NotBlank(message = "角色编码不能为空")
        @Pattern(regexp = "[a-z][a-z0-9:_-]{1,63}", message = "角色编码格式不正确")
        String roleCode,
        /** 角色名称。 */
        @NotBlank(message = "角色名称不能为空")
        @Size(max = 64, message = "角色名称不能超过64个字符")
        String roleName,
        /** 角色描述。 */
        @Size(max = 255, message = "角色描述不能超过255个字符")
        String description) {
}
