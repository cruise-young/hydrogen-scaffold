package com.hydrogen.core.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hydrogen.core.infrastructure.model.BaseEntity;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@TableName("sys_operation_log")
public class SysOperationLogEntity extends BaseEntity {

    /**
     * 日志类型：LOGIN-登录，OPERATION-业务操作。
     */
    private String logType;
    /**
     * 所属模块。
     */
    private String moduleName;
    /**
     * 操作名称。
     */
    private String actionName;
    /** 操作资源类型。 */
    private String resourceType;
    /** 操作资源ID。 */
    private String resourceId;
    /**
     * 操作人ID。
     */
    private String operatorId;
    /**
     * 操作人名称。
     */
    private String operatorName;
    /**
     * HTTP请求方法。
     */
    private String requestMethod;
    /**
     * 请求路径。
     */
    private String requestPath;
    /**
     * 客户端IP地址。
     */
    private String ipAddress;
    /**
     * 客户端User-Agent。
     */
    private String userAgent;
    /**
     * 操作结果：SUCCESS-成功，FAILED-失败。
     */
    private String resultStatus;
    /**
     * 错误信息。
     */
    private String errorMessage;
    /**
     * 执行耗时，单位：毫秒。
     */
    private Long durationMs;
}
