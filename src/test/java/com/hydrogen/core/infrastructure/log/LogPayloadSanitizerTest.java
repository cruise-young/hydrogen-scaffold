package com.hydrogen.core.infrastructure.log;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LogPayloadSanitizerTest {

    private final LogPayloadSanitizer sanitizer = new LogPayloadSanitizer(new ObjectMapper());

    @Test
    void masksSensitiveFieldsInNestedJson() {
        String payload = """
                {"username":"admin","newPassword":"raw-password","result":{"tokenValue":"raw-token"}}
                """;

        String result = sanitizer.sanitize(payload, 1024);

        assertThat(result)
                .contains("\"username\":\"admin\"")
                .contains("\"newPassword\":\"******\"")
                .contains("\"tokenValue\":\"******\"")
                .doesNotContain("raw-password", "raw-token");
    }

    @Test
    void masksFormPayloadAndLimitsLength() {
        String result = sanitizer.sanitize("username=admin&password=raw-password&note=123456789", 40);

        assertThat(result)
                .contains("password=******")
                .doesNotContain("raw-password")
                .endsWith("...[truncated]");
    }
}
