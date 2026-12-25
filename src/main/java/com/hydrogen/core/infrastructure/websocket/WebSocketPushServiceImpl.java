package com.hydrogen.core.infrastructure.websocket;

import com.hydrogen.core.infrastructure.constant.RequestHeaderConstants;
import com.hydrogen.core.infrastructure.log.TraceIdSupport;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessageType;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

/** 通过 Spring STOMP 消息模板实现面向用户的主动推送。 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WebSocketPushServiceImpl implements WebSocketPushService {

    private final SimpMessagingTemplate messagingTemplate;

    @Override
    public void sendToUser(String userId, String type, Object data) {
        String traceId = MDC.get(TraceIdSupport.MDC_TRACE_ID);
        if (traceId == null) {
            traceId = TraceIdSupport.newTraceId();
        }
        WebSocketResponse<Object> response = WebSocketResponse.of(type, data, traceId);
        SimpMessageHeaderAccessor headers = SimpMessageHeaderAccessor.create(SimpMessageType.MESSAGE);
        headers.setNativeHeader(RequestHeaderConstants.X_TRACE_ID, traceId);
        headers.setLeaveMutable(true);
        messagingTemplate.convertAndSendToUser(userId, "/queue/messages", response, headers.getMessageHeaders());
        log.info("WebSocket主动推送 traceId={}, userId={}, type={}", traceId, userId, type);
    }
}
