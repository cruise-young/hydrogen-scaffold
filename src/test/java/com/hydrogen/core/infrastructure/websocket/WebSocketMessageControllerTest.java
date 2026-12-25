package com.hydrogen.core.infrastructure.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hydrogen.core.infrastructure.constant.RequestHeaderConstants;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;

import java.security.Principal;

import static org.assertj.core.api.Assertions.assertThat;

class WebSocketMessageControllerTest {

    @Test
    void returnsMessageToCurrentUserWithSameTraceId() {
        WebSocketMessageController controller = new WebSocketMessageController();
        WebSocketRequest request = new WebSocketRequest(
                "TASK_STATUS",
                new ObjectMapper().createObjectNode().put("status", "READY")
        );
        Principal principal = () -> "user-001";
        StompHeaderAccessor accessor = StompHeaderAccessor.create(StompCommand.SEND);
        accessor.setNativeHeader(RequestHeaderConstants.X_TRACE_ID, "trace-ws-002");

        WebSocketResponse<com.fasterxml.jackson.databind.JsonNode> response =
                controller.handleMessage(request, principal, accessor);

        assertThat(response.type()).isEqualTo("TASK_STATUS");
        assertThat(response.traceId()).isEqualTo("trace-ws-002");
        assertThat(response.data().get("status").asText()).isEqualTo("READY");
        assertThat(response.timestamp()).isNotBlank();
    }
}
