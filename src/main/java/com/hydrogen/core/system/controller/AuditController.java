package com.hydrogen.core.system.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.hydrogen.core.infrastructure.api.PageQuery;
import com.hydrogen.core.infrastructure.api.PageResult;
import com.hydrogen.core.infrastructure.api.R;
import com.hydrogen.core.system.constant.SystemPermissionCodes;
import com.hydrogen.core.system.dto.AuditLogQuery;
import com.hydrogen.core.system.dto.OperationLogView;
import com.hydrogen.core.system.service.AuditCsvExporter;
import com.hydrogen.core.system.service.AuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/api/v1/audit/logs")
@RequiredArgsConstructor
public class AuditController {

    private static final DateTimeFormatter FILE_TIME = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final AuditService auditService;
    private final AuditCsvExporter csvExporter;

    @Value("${app.audit.export-max-rows:10000}")
    private int exportMaxRows;

    @GetMapping
    @SaCheckPermission(SystemPermissionCodes.AUDIT_LOG_LIST)
    public R<PageResult<OperationLogView>> list(
            @RequestParam(required = false) Integer pageNo,
            @RequestParam(required = false) Integer pageSize,
            @RequestParam(required = false) String logType,
            @RequestParam(required = false) String operatorName,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        return R.ok(auditService.list(query(pageNo, pageSize, logType, operatorName, keyword, startTime, endTime)));
    }

    @GetMapping("/export")
    @SaCheckPermission(SystemPermissionCodes.AUDIT_LOG_EXPORT)
    public ResponseEntity<byte[]> export(
            @RequestParam(required = false) String logType,
            @RequestParam(required = false) String operatorName,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        int limit = Math.max(1, Math.min(exportMaxRows, 100_000));
        AuditLogQuery query = query(1, 100, logType, operatorName, keyword, startTime, endTime);
        byte[] content = csvExporter.export(auditService.findForExport(query, limit));
        String filename = "audit-logs-" + LocalDateTime.now().format(FILE_TIME) + ".csv";
        return ResponseEntity.ok()
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(filename, StandardCharsets.UTF_8).build().toString())
                .body(content);
    }

    private AuditLogQuery query(
            Integer pageNo,
            Integer pageSize,
            String logType,
            String operatorName,
            String keyword,
            LocalDateTime startTime,
            LocalDateTime endTime) {
        return new AuditLogQuery(
                PageQuery.of(pageNo, pageSize), logType, operatorName, keyword, startTime, endTime);
    }
}
