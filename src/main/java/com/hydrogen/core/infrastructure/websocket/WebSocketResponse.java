package com.hydrogen.core.infrastructure.websocket;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public record WebSocketResponse<T>(String type, T data, String traceId, String timestamp) {

    private static final DateTimeFormatter TIMESTAMP_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static <T> WebSocketResponse<T> of(String type, T data, String traceId) {
        return new WebSocketResponse<>(type, data, traceId, LocalDateTime.now().format(TIMESTAMP_FORMATTER));
    }
}
