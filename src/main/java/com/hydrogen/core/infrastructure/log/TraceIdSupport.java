package com.hydrogen.core.infrastructure.log;

import com.hydrogen.core.infrastructure.constant.RequestHeaderConstants;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.util.StringUtils;

import java.util.UUID;
import java.util.regex.Pattern;

public final class TraceIdSupport {

    public static final String MDC_TRACE_ID = "traceId";
    public static final String REQUEST_ATTRIBUTE = TraceIdSupport.class.getName() + ".traceId";

    private static final Pattern TRACE_ID_PATTERN = Pattern.compile("[A-Za-z0-9._-]{1,64}");

    private TraceIdSupport() {
    }

    public static String resolve(HttpServletRequest request) {
        String traceId = normalize(request.getHeader(RequestHeaderConstants.X_TRACE_ID));
        if (traceId != null) {
            return traceId;
        }
        String legacyRequestId = normalize(request.getHeader(RequestHeaderConstants.X_REQUEST_ID));
        return legacyRequestId != null ? legacyRequestId : newTraceId();
    }

    public static String newTraceId() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    public static String normalize(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        String candidate = value.trim();
        return TRACE_ID_PATTERN.matcher(candidate).matches() ? candidate : null;
    }
}
