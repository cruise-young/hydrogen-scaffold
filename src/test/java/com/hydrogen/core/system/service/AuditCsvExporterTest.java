package com.hydrogen.core.system.service;

import com.hydrogen.core.system.dto.OperationLogView;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class AuditCsvExporterTest {

    @Test
    void writesUtf8BomEscapesCsvAndNeutralizesFormulas() {
        OperationLogView log = new OperationLogView(
                "1", "OPERATION", "用户,管理", "=危险公式", "USER", "+100",
                "admin", "PUT", "/api/v1/system/users/1", "127.0.0.1", "SUCCESS", null,
                12L, "2026-10-02 12:00:00");

        String csv = new String(new AuditCsvExporter().export(List.of(log)), StandardCharsets.UTF_8);

        assertThat(csv).startsWith("\uFEFF");
        assertThat(csv).contains("\"用户,管理\"");
        assertThat(csv).contains("\"'=危险公式\"");
        assertThat(csv).contains("\"'+100\"");
    }
}
