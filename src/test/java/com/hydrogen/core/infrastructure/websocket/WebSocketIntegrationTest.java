package com.hydrogen.core.infrastructure.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hydrogen.core.infrastructure.constant.RequestHeaderConstants;
import com.hydrogen.core.infrastructure.log.LogPayloadSanitizer;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.messaging.simp.stomp.StompFrameHandler;
import org.springframework.messaging.simp.stomp.StompHeaders;
import org.springframework.messaging.simp.stomp.StompSession;
import org.springframework.messaging.simp.stomp.StompSessionHandlerAdapter;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.messaging.WebSocketStompClient;
import org.springframework.messaging.converter.MappingJackson2MessageConverter;
import org.springframework.web.socket.WebSocketHttpHeaders;

import java.lang.reflect.Type;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(
        classes = WebSocketIntegrationTest.TestApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "app.websocket.endpoint=/api/v1/ws",
                "app.cors.allowed-origins=http://localhost",
                "app.logging.max-payload-length=1024"
        }
)
class WebSocketIntegrationTest {

    @LocalServerPort
    private int port;

    @Test
    void authenticatedClientCanSendAndReceiveMessage() throws Exception {
        WebSocketStompClient stompClient = new WebSocketStompClient(new StandardWebSocketClient());
        stompClient.setMessageConverter(new MappingJackson2MessageConverter());
        StompHeaders connectHeaders = new StompHeaders();
        connectHeaders.add(RequestHeaderConstants.AUTHORIZATION, "Bearer integration-token");
        connectHeaders.add(RequestHeaderConstants.X_TRACE_ID, "trace-connect-001");
        StompSession session = stompClient.connectAsync(
                "ws://127.0.0.1:" + port + "/api/v1/ws",
                new WebSocketHttpHeaders(),
                connectHeaders,
                new StompSessionHandlerAdapter() {
                }
        ).get(5, TimeUnit.SECONDS);
        CompletableFuture<WebSocketResponse<?>> responseFuture = new CompletableFuture<>();

        try {
            session.subscribe("/user/queue/messages", new StompFrameHandler() {
                @Override
                public Type getPayloadType(StompHeaders headers) {
                    return WebSocketResponse.class;
                }

                @Override
                public void handleFrame(StompHeaders headers, Object payload) {
                    responseFuture.complete((WebSocketResponse<?>) payload);
                }
            });
            StompHeaders sendHeaders = new StompHeaders();
            sendHeaders.setDestination("/app/message");
            sendHeaders.add(RequestHeaderConstants.X_TRACE_ID, "trace-message-001");
            session.send(sendHeaders, Map.of(
                    "type", "INTEGRATION_TEST",
                    "data", Map.of("status", "READY")
            ));

            WebSocketResponse<?> response = responseFuture.get(5, TimeUnit.SECONDS);

            assertThat(response.type()).isEqualTo("INTEGRATION_TEST");
            assertThat(response.traceId()).isEqualTo("trace-message-001");
            assertThat(response.data()).isEqualTo(Map.of("status", "READY"));
        } finally {
            if (session.isConnected()) {
                session.disconnect();
            }
            stompClient.stop();
        }
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration(exclude = DataSourceAutoConfiguration.class)
    @Import({WebSocketConfig.class, WebSocketMessageController.class})
    static class TestApplication {

        @Bean
        WebSocketTokenAuthenticator webSocketTokenAuthenticator() {
            return new WebSocketTokenAuthenticator() {
                @Override
                public String authenticate(String authorization) {
                    assertThat(authorization).isEqualTo("Bearer integration-token");
                    return "user-integration";
                }
            };
        }

        @Bean
        LogPayloadSanitizer logPayloadSanitizer(ObjectMapper objectMapper) {
            return new LogPayloadSanitizer(objectMapper);
        }

        @Bean
        WebSocketInboundInterceptor webSocketInboundInterceptor(
                WebSocketTokenAuthenticator authenticator,
                LogPayloadSanitizer payloadSanitizer) {
            return new WebSocketInboundInterceptor(authenticator, payloadSanitizer, 1024);
        }
    }
}
