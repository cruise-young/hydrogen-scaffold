package com.hydrogen.core.system.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.NotBlank;

public record UpdateStatusRequest(
        /** 状态：ENABLED-启用，DISABLED-停用。 */
        @NotBlank(message = "状态不能为空")
        @Pattern(regexp = "ENABLED|DISABLED", message = "账号状态不正确")
        String status
) {
}
