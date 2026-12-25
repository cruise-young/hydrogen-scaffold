package com.hydrogen.core.infrastructure.websocket;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.constraints.NotBlank;

public record WebSocketRequest(
        @NotBlank(message = "消息类型不能为空") String type,
        JsonNode data
) {
}
