package com.hydrogen.core.system.dto;

import jakarta.validation.constraints.NotNull;

import java.util.List;

public record IdListRequest(
        /** 目标记录ID列表。 */
        @NotNull(message = "ID列表不能为空") List<String> ids
) {
}
