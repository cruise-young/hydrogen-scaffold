package com.hydrogen.core;

import com.hydrogen.core.infrastructure.api.R;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RTest {

    @Test
    void successResponseUsesConfiguredCodeAndTimestamp() {
        R<String> response = R.ok("data");

        assertThat(response.getCode()).isEqualTo("0000");
        assertThat(response.getData()).isEqualTo("data");
        assertThat(response.getTimestamp()).matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}");
    }
}

