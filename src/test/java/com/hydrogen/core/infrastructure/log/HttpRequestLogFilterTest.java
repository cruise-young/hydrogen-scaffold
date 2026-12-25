package com.hydrogen.core.infrastructure.log;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hydrogen.core.infrastructure.constant.RequestHeaderConstants;
import com.hydrogen.core.infrastructure.context.ClientRequestContextHolder;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.util.StreamUtils;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class HttpRequestLogFilterTest {

    @Test
    void logsSanitizedRequestAndResponseWithTraceId() throws Exception {
        LogPayloadSanitizer sanitizer = new LogPayloadSanitizer(new ObjectMapper());
        HttpRequestLogFilter filter = new HttpRequestLogFilter(sanitizer, 1024);
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/v1/auth/login");
        request.setContentType("application/json");
        request.setCharacterEncoding(StandardCharsets.UTF_8.name());
        request.addHeader(RequestHeaderConstants.X_TRACE_ID, "trace-test-001");
        request.setContent("{\"username\":\"admin\",\"password\":\"raw-password\"}"
                .getBytes(StandardCharsets.UTF_8));
        MockHttpServletResponse response = new MockHttpServletResponse();
        Logger logger = (Logger) LoggerFactory.getLogger(HttpRequestLogFilter.class);
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        logger.addAppender(appender);

        try {
            filter.doFilter(request, response, (wrappedRequest, wrappedResponse) -> {
                StreamUtils.copyToString(wrappedRequest.getInputStream(), StandardCharsets.UTF_8);
                wrappedResponse.setContentType("application/json");
                wrappedResponse.getWriter().write("{\"code\":\"0000\",\"tokenValue\":\"raw-token\"}");
            });
        } finally {
            logger.detachAppender(appender);
            appender.stop();
        }

        List<String> messages = appender.list.stream().map(ILoggingEvent::getFormattedMessage).toList();
        assertThat(messages).anySatisfy(message -> assertThat(message)
                .contains("HTTP请求开始", "trace-test-001", "/api/v1/auth/login"));
        assertThat(messages).anySatisfy(message -> assertThat(message)
                .contains("HTTP请求结束", "\"password\":\"******\"", "\"tokenValue\":\"******\"")
                .doesNotContain("raw-password", "raw-token"));
        assertThat(response.getHeader(RequestHeaderConstants.X_TRACE_ID)).isEqualTo("trace-test-001");
        assertThat(response.getContentAsString()).contains("raw-token");
        assertThat(MDC.get(TraceIdSupport.MDC_TRACE_ID)).isNull();
        assertThat(ClientRequestContextHolder.get()).isEmpty();
    }
}
