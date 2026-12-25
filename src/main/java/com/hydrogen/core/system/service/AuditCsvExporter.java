package com.hydrogen.core.system.service;

import com.hydrogen.core.system.dto.OperationLogView;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Component
public class AuditCsvExporter {

    private static final String UTF_8_BOM = "\uFEFF";

    public byte[] export(List<OperationLogView> logs) {
        StringBuilder csv = new StringBuilder(UTF_8_BOM);
        appendRow(csv, List.of("日志类型", "模块", "操作", "资源类型", "资源ID", "操作人", "请求方法",
                "请求路径", "客户端IP", "结果", "失败原因", "耗时(ms)", "操作时间"));
        for (OperationLogView log : logs) {
            appendRow(csv, List.of(
                    value(log.logType()), value(log.moduleName()), value(log.actionName()),
                    value(log.resourceType()), value(log.resourceId()), value(log.operatorName()),
                    value(log.requestMethod()), value(log.requestPath()), value(log.ipAddress()),
                    value(log.resultStatus()), value(log.errorMessage()), value(log.durationMs()),
                    value(log.createTime())));
        }
        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    private void appendRow(StringBuilder csv, List<String> cells) {
        for (int index = 0; index < cells.size(); index++) {
            if (index > 0) {
                csv.append(',');
            }
            csv.append('"').append(neutralize(cells.get(index)).replace("\"", "\"\"")).append('"');
        }
        csv.append("\r\n");
    }

    private String neutralize(String value) {
        if (!value.isEmpty() && "=+-@".indexOf(value.charAt(0)) >= 0) {
            return "'" + value;
        }
        return value;
    }

    private String value(Object value) {
        return value == null ? "" : value.toString();
    }
}
