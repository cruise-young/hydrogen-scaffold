package com.hydrogen.core.infrastructure.websocket;

import com.fasterxml.jackson.databind.JsonNode;
import com.hydrogen.core.infrastructure.constant.RequestHeaderConstants;
import com.hydrogen.core.infrastructure.log.TraceIdSupport;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Slf4j
@Controller
public class WebSocketMessageController {

    @MessageMapping("/message")
    @SendToUser("/queue/messages")
    public WebSocketResponse<JsonNode> handleMessage(
            @Valid WebSocketRequest request,
            Principal principal,
            StompHeaderAccessor accessor) {
        String traceId = resolveTraceId(accessor);
        WebSocketResponse<JsonNode> response = WebSocketResponse.of(request.type(), request.data(), traceId);
        log.info("WebSocket消息响应 traceId={}, userId={}, type={}", traceId, principal.getName(), request.type());
        return response;
    }

    @MessageMapping("/ping")
    @SendToUser("/queue/messages")
    public WebSocketResponse<String> ping(Principal principal, StompHeaderAccessor accessor) {
        String traceId = resolveTraceId(accessor);
        log.debug("WebSocket心跳响应 traceId={}, userId={}", traceId, principal.getName());
        return WebSocketResponse.of("PONG", "pong", traceId);
    }

    private String resolveTraceId(StompHeaderAccessor accessor) {
        String traceId = TraceIdSupport.normalize(
                accessor.getFirstNativeHeader(RequestHeaderConstants.X_TRACE_ID)
        );
        return traceId == null ? TraceIdSupport.newTraceId() : traceId;
    }
}
