package com.hydrogen.core.infrastructure.websocket;

/** 定义向指定用户主动推送 WebSocket 消息的能力。 */
public interface WebSocketPushService {

    void sendToUser(String userId, String type, Object data);
}
