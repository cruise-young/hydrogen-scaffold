package com.hydrogen.core.system.service;

import com.hydrogen.core.infrastructure.api.PageResult;
import com.hydrogen.core.system.dto.AuditLogQuery;
import com.hydrogen.core.system.dto.OperationLogView;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

/** 提供操作、登录和安全审计的记录与查询能力。 */
public interface AuditService {

    void recordOperation(
            String module,
            String action,
            String resourceType,
            String resourceId,
            String result,
            String errorMessage,
            long durationMs,
            HttpServletRequest request);

    void recordLogin(String username, boolean success, String action, HttpServletRequest request);

    void recordSecurity(String operatorName, String action, boolean success, HttpServletRequest request);

    PageResult<OperationLogView> list(AuditLogQuery query);

    List<OperationLogView> findForExport(AuditLogQuery query, int limit);
}
