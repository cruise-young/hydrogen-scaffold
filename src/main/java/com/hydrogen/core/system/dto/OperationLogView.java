package com.hydrogen.core.system.dto;

public record OperationLogView(
        /** 审计日志ID。 */
        String id,
        /** 日志类型。 */
        String logType,
        /** 所属模块。 */
        String moduleName,
        /** 操作名称。 */
        String actionName,
        /** 操作资源类型。 */
        String resourceType,
        /** 操作资源ID。 */
        String resourceId,
        /** 操作人名称。 */
        String operatorName,
        /** HTTP请求方法。 */
        String requestMethod,
        /** 请求路径。 */
        String requestPath,
        /** 客户端IP地址。 */
        String ipAddress,
        /** 操作结果。 */
        String resultStatus,
        /** 失败原因。 */
        String errorMessage,
        /** 执行耗时，单位：毫秒。 */
        Long durationMs,
        /** 创建时间。 */
        String createTime) {
}
