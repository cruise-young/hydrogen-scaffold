package com.hydrogen.core.system.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.hydrogen.core.infrastructure.api.ErrorCode;
import com.hydrogen.core.infrastructure.api.PageResult;
import com.hydrogen.core.infrastructure.context.ClientRequestContext;
import com.hydrogen.core.infrastructure.context.ClientRequestContextHolder;
import com.hydrogen.core.infrastructure.exception.CommonException;
import com.hydrogen.core.infrastructure.id.IdGenerator;
import com.hydrogen.core.infrastructure.monitoring.SystemMetrics;
import com.hydrogen.core.system.dto.AuditLogQuery;
import com.hydrogen.core.system.dto.OperationLogView;
import com.hydrogen.core.system.entity.SysOperationLogEntity;
import com.hydrogen.core.system.entity.SysUserEntity;
import com.hydrogen.core.system.repository.SysOperationLogRepository;
import com.hydrogen.core.system.repository.SysUserRepository;
import com.hydrogen.core.system.service.AuditService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.format.DateTimeFormatter;
import java.util.List;

/** 基于数据库持久化审计记录，并在写入失败时降级为指标与告警日志。 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuditServiceImpl implements AuditService {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final SysOperationLogRepository operationLogRepository;
    private final SysUserRepository userRepository;
    private final IdGenerator idGenerator;
    private final SystemMetrics systemMetrics;

    @Override
    public void recordOperation(
            String module,
            String action,
            String resourceType,
            String resourceId,
            String result,
            String errorMessage,
            long durationMs,
            HttpServletRequest request) {
        save("OPERATION", module, action, resourceType, resourceId,
                currentOperatorName(), result, errorMessage, durationMs, request);
    }

    @Override
    public void recordLogin(String username, boolean success, String action, HttpServletRequest request) {
        save("LOGIN", "身份认证", action, null, null,
                username, success ? "SUCCESS" : "FAILED", null, 0, request);
    }

    @Override
    public void recordSecurity(String operatorName, String action, boolean success, HttpServletRequest request) {
        save("SECURITY", "账号安全", action, null, null,
                StringUtils.hasText(operatorName) ? operatorName : currentOperatorName(),
                success ? "SUCCESS" : "FAILED", null, 0, request);
    }

    @Override
    public PageResult<OperationLogView> list(AuditLogQuery query) {
        validateTimeRange(query);
        return PageResult.from(operationLogRepository.findPage(query), this::toView);
    }

    @Override
    public List<OperationLogView> findForExport(AuditLogQuery query, int limit) {
        validateTimeRange(query);
        return operationLogRepository.findForExport(query, limit).stream().map(this::toView).toList();
    }

    private void validateTimeRange(AuditLogQuery query) {
        if (query.startTime() != null && query.endTime() != null && query.startTime().isAfter(query.endTime())) {
            throw CommonException.instance(ErrorCode.PARAM_INVALID, "开始时间不能晚于结束时间");
        }
    }

    private void save(
            String logType,
            String module,
            String action,
            String resourceType,
            String resourceId,
            String operatorName,
            String result,
            String errorMessage,
            long durationMs,
            HttpServletRequest request) {
        try {
            SysOperationLogEntity operationLog = new SysOperationLogEntity();
            operationLog.setId(idGenerator.nextId());
            operationLog.setLogType(logType);
            operationLog.setModuleName(module);
            operationLog.setActionName(action);
            operationLog.setResourceType(resourceType);
            operationLog.setResourceId(resourceId);
            operationLog.setOperatorId(currentOperatorId());
            operationLog.setOperatorName(operatorName);
            operationLog.setRequestMethod(request.getMethod());
            operationLog.setRequestPath(request.getRequestURI());
            operationLog.setIpAddress(resolveIp(request));
            operationLog.setUserAgent(resolveUserAgent(request));
            operationLog.setResultStatus(result);
            operationLog.setErrorMessage(limit(errorMessage, 500));
            operationLog.setDurationMs(durationMs);
            operationLogRepository.save(operationLog);
        } catch (Exception exception) {
            systemMetrics.recordAuditWriteFailure();
            log.warn("Unable to persist audit log: {}", exception.getMessage());
        }
    }

    private OperationLogView toView(SysOperationLogEntity log) {
        return new OperationLogView(
                log.getId(),
                log.getLogType(),
                log.getModuleName(),
                log.getActionName(),
                log.getResourceType(),
                log.getResourceId(),
                log.getOperatorName(),
                log.getRequestMethod(),
                log.getRequestPath(),
                log.getIpAddress(),
                log.getResultStatus(),
                log.getErrorMessage(),
                log.getDurationMs(),
                log.getCreateTime() == null ? null : log.getCreateTime().format(DATE_TIME_FORMATTER)
        );
    }

    private String currentOperatorId() {
        try {
            return StpUtil.isLogin() ? StpUtil.getLoginIdAsString() : "ANONYMOUS";
        } catch (Exception ignored) {
            return "ANONYMOUS";
        }
    }

    private String currentOperatorName() {
        try {
            if (!StpUtil.isLogin()) {
                return "anonymous";
            }
            SysUserEntity user = userRepository.getById(StpUtil.getLoginIdAsString());
            return user == null ? "unknown" : user.getUsername();
        } catch (Exception ignored) {
            return "unknown";
        }
    }

    private String resolveIp(HttpServletRequest request) {
        String contextIp = ClientRequestContextHolder.get()
                .map(ClientRequestContext::clientIp)
                .orElse(null);
        if (StringUtils.hasText(contextIp)) {
            return contextIp;
        }
        String forwarded = request.getHeader("X-Forwarded-For");
        if (StringUtils.hasText(forwarded)) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private String resolveUserAgent(HttpServletRequest request) {
        return ClientRequestContextHolder.get()
                .map(ClientRequestContext::userAgent)
                .orElseGet(() -> limit(request.getHeader("User-Agent"), 500));
    }

    private String limit(String value, int maxLength) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return value.length() <= maxLength ? value : value.substring(0, maxLength);
    }
}
