package com.hydrogen.core.infrastructure.context;

/**
 * 当前 HTTP 请求的通用上下文。
 *
 * @param traceId 请求追踪标识
 * @param clientIp 客户端 IP 地址
 * @param userAgent 客户端 User-Agent
 */
public record ClientRequestContext(String traceId, String clientIp, String userAgent) {
}
