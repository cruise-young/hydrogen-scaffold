package com.hydrogen.core.infrastructure.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hydrogen.core.infrastructure.constant.RequestHeaderConstants;
import com.hydrogen.core.infrastructure.log.LogPayloadSanitizer;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageDeliveryException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ExecutorSubscribableChannel;
import org.springframework.messaging.support.MessageBuilder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
class WebSocketInboundInterceptorTest {

    @Test
    void authenticatesConnectFrameAndSetsPrincipal() {
        WebSocketTokenAuthenticator authenticator = new WebSocketTokenAuthenticator() {
            @Override
            public String authenticate(String authorization) {
                assertThat(authorization).isEqualTo("Bearer valid-token");
                return "user-001";
            }
        };
        WebSocketInboundInterceptor interceptor = createInterceptor(authenticator);
        StompHeaderAccessor accessor = StompHeaderAccessor.create(StompCommand.CONNECT);
        accessor.setNativeHeader(RequestHeaderConstants.AUTHORIZATION, "Bearer valid-token");
        accessor.setNativeHeader(RequestHeaderConstants.X_TRACE_ID, "trace-ws-001");
        Message<byte[]> message = MessageBuilder.createMessage(new byte[0], accessor.getMessageHeaders());

        Message<?> result = interceptor.preSend(message, new ExecutorSubscribableChannel());

        StompHeaderAccessor resultAccessor = StompHeaderAccessor.wrap(result);
        assertThat(resultAccessor.getUser()).isNotNull();
        assertThat(resultAccessor.getUser().getName()).isEqualTo("user-001");
        assertThat(resultAccessor.getFirstNativeHeader(RequestHeaderConstants.X_TRACE_ID))
                .isEqualTo("trace-ws-001");
    }

    @Test
    void rejectsUnauthenticatedSendFrame() {
        WebSocketInboundInterceptor interceptor = createInterceptor(new WebSocketTokenAuthenticator());
        StompHeaderAccessor accessor = StompHeaderAccessor.create(StompCommand.SEND);
        accessor.setDestination("/app/message");
        Message<byte[]> message = MessageBuilder.createMessage("{}".getBytes(), accessor.getMessageHeaders());

        assertThatThrownBy(() -> interceptor.preSend(
                message,
                new ExecutorSubscribableChannel()
        )).isInstanceOf(MessageDeliveryException.class)
                .hasMessageContaining("未认证");
    }

    private WebSocketInboundInterceptor createInterceptor(WebSocketTokenAuthenticator authenticator) {
        return new WebSocketInboundInterceptor(
                authenticator,
                new LogPayloadSanitizer(new ObjectMapper()),
                1024
        );
    }
}
