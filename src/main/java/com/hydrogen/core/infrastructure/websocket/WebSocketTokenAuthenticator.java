package com.hydrogen.core.infrastructure.websocket;

import cn.dev33.satoken.stp.StpUtil;
import org.springframework.messaging.MessageDeliveryException;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class WebSocketTokenAuthenticator {

    private static final String BEARER_PREFIX = "Bearer ";

    public String authenticate(String authorization) {
        if (!StringUtils.hasText(authorization) || !authorization.regionMatches(true, 0, BEARER_PREFIX, 0,
                BEARER_PREFIX.length())) {
            throw new MessageDeliveryException("WebSocket连接缺少有效的Authorization请求头");
        }

        String token = authorization.substring(BEARER_PREFIX.length()).trim();
        if (!StringUtils.hasText(token)) {
            throw new MessageDeliveryException("WebSocket连接缺少有效令牌");
        }

        Object loginId = StpUtil.getLoginIdByToken(token);
        if (loginId == null) {
            throw new MessageDeliveryException("WebSocket登录状态已失效");
        }
        return loginId.toString();
    }
}
