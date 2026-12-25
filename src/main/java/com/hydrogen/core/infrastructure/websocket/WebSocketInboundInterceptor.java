package com.hydrogen.core.infrastructure.websocket;

import com.hydrogen.core.infrastructure.constant.RequestHeaderConstants;
import com.hydrogen.core.infrastructure.log.LogPayloadSanitizer;
import com.hydrogen.core.infrastructure.log.TraceIdSupport;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageDeliveryException;
import org.springframework.messaging.MessageHandler;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ExecutorChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Slf4j
@Component
public class WebSocketInboundInterceptor implements ExecutorChannelInterceptor {

    private static final String SESSION_TRACE_ID = WebSocketInboundInterceptor.class.getName() + ".traceId";
    private static final String DISCONNECT_LOGGED = WebSocketInboundInterceptor.class.getName() + ".disconnectLogged";

    private final WebSocketTokenAuthenticator tokenAuthenticator;
    private final LogPayloadSanitizer payloadSanitizer;
    private final int maxPayloadLength;

    public WebSocketInboundInterceptor(
            WebSocketTokenAuthenticator tokenAuthenticator,
            LogPayloadSanitizer payloadSanitizer,
            @Value("${app.logging.max-payload-length:8192}") int maxPayloadLength) {
        this.tokenAuthenticator = tokenAuthenticator;
        this.payloadSanitizer = payloadSanitizer;
        this.maxPayloadLength = maxPayloadLength;
    }

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor existingAccessor =
                MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        boolean rebuildMessage = existingAccessor == null || !existingAccessor.isMutable();
        StompHeaderAccessor accessor = rebuildMessage ? StompHeaderAccessor.wrap(message) : existingAccessor;
        if (accessor.getCommand() == null) {
            return message;
        }

        String traceId = resolveTraceId(accessor);
        if (StompCommand.CONNECT.equals(accessor.getCommand())) {
            String userId = tokenAuthenticator.authenticate(
                    accessor.getFirstNativeHeader(RequestHeaderConstants.AUTHORIZATION)
            );
            accessor.setUser(() -> userId);
            if (accessor.getSessionAttributes() != null) {
                accessor.getSessionAttributes().put(SESSION_TRACE_ID, traceId);
            }
            log.info("WebSocket连接认证成功 traceId={}, userId={}, sessionId={}",
                    traceId, userId, accessor.getSessionId());
            return resultMessage(message, accessor, rebuildMessage);
        }

        if (requiresAuthentication(accessor.getCommand()) && accessor.getUser() == null) {
            throw new MessageDeliveryException("WebSocket连接未认证");
        }

        if (StompCommand.SEND.equals(accessor.getCommand())) {
            log.info(
                    "WebSocket消息接收 traceId={}, userId={}, destination={}, payload={}",
                    traceId,
                    accessor.getUser() == null ? null : accessor.getUser().getName(),
                    accessor.getDestination(),
                    payloadSanitizer.sanitize(payloadAsString(message.getPayload()), maxPayloadLength)
            );
        } else if (StompCommand.DISCONNECT.equals(accessor.getCommand()) && shouldLogDisconnect(accessor)) {
            log.info("WebSocket连接断开 traceId={}, userId={}, sessionId={}",
                    traceId,
                    accessor.getUser() == null ? null : accessor.getUser().getName(),
                    accessor.getSessionId());
        }
        return resultMessage(message, accessor, rebuildMessage);
    }

    @Override
    public Message<?> beforeHandle(Message<?> message, MessageChannel channel, MessageHandler handler) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor != null) {
            MDC.put(TraceIdSupport.MDC_TRACE_ID, resolveTraceId(accessor));
        }
        return message;
    }

    @Override
    public void afterMessageHandled(
            Message<?> message,
            MessageChannel channel,
            MessageHandler handler,
            Exception exception) {
        MDC.remove(TraceIdSupport.MDC_TRACE_ID);
    }

    private String resolveTraceId(StompHeaderAccessor accessor) {
        String traceId = TraceIdSupport.normalize(
                accessor.getFirstNativeHeader(RequestHeaderConstants.X_TRACE_ID)
        );
        if (traceId == null && accessor.getSessionAttributes() != null) {
            traceId = (String) accessor.getSessionAttributes().get(SESSION_TRACE_ID);
        }
        if (traceId == null) {
            traceId = TraceIdSupport.newTraceId();
            accessor.setNativeHeader(RequestHeaderConstants.X_TRACE_ID, traceId);
        }
        return traceId;
    }

    private boolean requiresAuthentication(StompCommand command) {
        return StompCommand.SEND.equals(command)
                || StompCommand.SUBSCRIBE.equals(command)
                || StompCommand.UNSUBSCRIBE.equals(command);
    }

    private String payloadAsString(Object payload) {
        if (payload instanceof byte[] bytes) {
            return new String(bytes, StandardCharsets.UTF_8);
        }
        return String.valueOf(payload);
    }

    private boolean shouldLogDisconnect(StompHeaderAccessor accessor) {
        if (accessor.getSessionAttributes() == null) {
            return true;
        }
        return accessor.getSessionAttributes().putIfAbsent(DISCONNECT_LOGGED, Boolean.TRUE) == null;
    }

    private Message<?> resultMessage(
            Message<?> originalMessage,
            StompHeaderAccessor accessor,
            boolean rebuildMessage) {
        if (!rebuildMessage) {
            return originalMessage;
        }
        return MessageBuilder.createMessage(originalMessage.getPayload(), accessor.getMessageHeaders());
    }
}
