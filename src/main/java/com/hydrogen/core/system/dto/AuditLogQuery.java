package com.hydrogen.core.system.dto;

import com.hydrogen.core.infrastructure.api.PageQuery;

import java.time.LocalDateTime;

public record AuditLogQuery(
        /** 分页参数。 */
        PageQuery page,
        /** 日志类型。 */
        String logType,
        /** 操作人账号。 */
        String operatorName,
        /** 模块、动作或资源关键字。 */
        String keyword,
        /** 查询开始时间。 */
        LocalDateTime startTime,
        /** 查询结束时间。 */
        LocalDateTime endTime) {
}
