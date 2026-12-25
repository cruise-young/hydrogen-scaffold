package com.hydrogen.core.infrastructure.log;

import com.hydrogen.core.infrastructure.constant.RequestHeaderConstants;
import com.hydrogen.core.infrastructure.context.ClientRequestContext;
import com.hydrogen.core.infrastructure.context.ClientRequestContextHolder;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class HttpRequestLogFilter extends OncePerRequestFilter {

    private final LogPayloadSanitizer payloadSanitizer;
    private final int maxPayloadLength;

    @Value("${app.logging.slow-request-threshold-ms:1000}")
    private long slowRequestThresholdMs = 1000;

    public HttpRequestLogFilter(
            LogPayloadSanitizer payloadSanitizer,
            @Value("${app.logging.max-payload-length:8192}") int maxPayloadLength) {
        this.payloadSanitizer = payloadSanitizer;
        this.maxPayloadLength = maxPayloadLength;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        String traceId = TraceIdSupport.resolve(request);
        ContentCachingRequestWrapper requestWrapper = new ContentCachingRequestWrapper(request, maxPayloadLength + 1);
        ContentCachingResponseWrapper responseWrapper = new ContentCachingResponseWrapper(response);
        long startNanos = System.nanoTime();

        prepareContext(request, response, traceId);
        log.info(
                "HTTP请求开始 traceId={}, method={}, uri={}, query={}, clientIp={}",
                traceId,
                request.getMethod(),
                request.getRequestURI(),
                payloadSanitizer.sanitize(request.getQueryString(), maxPayloadLength),
                resolveClientIp(request)
        );

        try {
            filterChain.doFilter(requestWrapper, responseWrapper);
        } finally {
            try {
                long durationMs = (System.nanoTime() - startNanos) / 1_000_000;
                String message = "HTTP请求结束 traceId={}, method={}, uri={}, status={}, durationMs={}, requestBody={}, responseBody={}";
                Object[] arguments = {
                        traceId, request.getMethod(), request.getRequestURI(), responseWrapper.getStatus(), durationMs,
                        readRequestBody(requestWrapper), readResponseBody(responseWrapper)
                };
                if (durationMs >= slowRequestThresholdMs) {
                    log.warn(message, arguments);
                } else {
                    log.info(message, arguments);
                }
                responseWrapper.copyBodyToResponse();
            } finally {
                ClientRequestContextHolder.clear();
                MDC.remove(TraceIdSupport.MDC_TRACE_ID);
            }
        }
    }

    private void prepareContext(HttpServletRequest request, HttpServletResponse response, String traceId) {
        request.setAttribute(TraceIdSupport.REQUEST_ATTRIBUTE, traceId);
        ClientRequestContextHolder.set(new ClientRequestContext(
                traceId,
                resolveClientIp(request),
                limit(request.getHeader(RequestHeaderConstants.USER_AGENT), 500)
        ));
        MDC.put(TraceIdSupport.MDC_TRACE_ID, traceId);
        response.setHeader(RequestHeaderConstants.X_TRACE_ID, traceId);
        response.setHeader(RequestHeaderConstants.X_REQUEST_ID, traceId);
    }

    private String readRequestBody(ContentCachingRequestWrapper request) {
        if (isBinaryContent(request.getContentType())) {
            return "[binary content omitted]";
        }
        return payloadSanitizer.sanitize(
                new String(request.getContentAsByteArray(), resolveCharset(request.getCharacterEncoding())),
                maxPayloadLength
        );
    }

    private String readResponseBody(ContentCachingResponseWrapper response) {
        if (isBinaryContent(response.getContentType())) {
            return "[binary content omitted]";
        }
        return payloadSanitizer.sanitize(
                new String(response.getContentAsByteArray(), resolveCharset(response.getCharacterEncoding())),
                maxPayloadLength
        );
    }

    private Charset resolveCharset(String characterEncoding) {
        if (!StringUtils.hasText(characterEncoding)) {
            return StandardCharsets.UTF_8;
        }
        try {
            return Charset.forName(characterEncoding);
        } catch (Exception exception) {
            return StandardCharsets.UTF_8;
        }
    }

    private boolean isBinaryContent(String contentType) {
        if (!StringUtils.hasText(contentType)) {
            return false;
        }
        String normalized = contentType.toLowerCase(Locale.ROOT);
        return normalized.startsWith("multipart/")
                || normalized.startsWith("image/")
                || normalized.startsWith("audio/")
                || normalized.startsWith("video/")
                || normalized.contains("application/octet-stream")
                || normalized.contains("application/pdf")
                || normalized.contains("application/zip");
    }

    private String resolveClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader(RequestHeaderConstants.X_FORWARDED_FOR);
        if (StringUtils.hasText(forwarded)) {
            return limit(forwarded.split(",")[0].trim(), 64);
        }
        return limit(request.getRemoteAddr(), 64);
    }

    private String limit(String value, int maxLength) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return value.length() <= maxLength ? value : value.substring(0, maxLength);
    }
}
