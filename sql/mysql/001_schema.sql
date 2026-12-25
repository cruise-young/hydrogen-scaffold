-- 在目标数据库中执行本脚本。数据库名称由部署环境决定，脚手架不做硬编码。

CREATE TABLE IF NOT EXISTS `sys_user` (
    `id` VARCHAR(32) NOT NULL COMMENT '主键ID',
    `username` VARCHAR(64) NOT NULL COMMENT '登录账号',
    `password` VARCHAR(100) NOT NULL COMMENT 'BCrypt密码哈希值',
    `real_name` VARCHAR(40) NOT NULL COMMENT '显示姓名',
    `status` VARCHAR(20) NOT NULL DEFAULT 'ENABLED' COMMENT '状态（ENABLED：启用；DISABLED：停用）',
    `last_login_time` DATETIME NULL COMMENT '最后登录时间',
    `delete_flag` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记（0：未删除；1：已删除）',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `create_by` VARCHAR(32) NULL COMMENT '创建人ID',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `update_by` VARCHAR(32) NULL COMMENT '更新人ID',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_sys_user_username` (`username`),
    KEY `idx_sys_user_status` (`status`, `delete_flag`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

CREATE TABLE IF NOT EXISTS `sys_role` (
    `id` VARCHAR(32) NOT NULL COMMENT '主键ID',
    `role_code` VARCHAR(64) NOT NULL COMMENT '角色编码',
    `role_name` VARCHAR(64) NOT NULL COMMENT '角色名称',
    `description` VARCHAR(255) NULL COMMENT '角色描述',
    `status` VARCHAR(20) NOT NULL DEFAULT 'ENABLED' COMMENT '状态（ENABLED：启用；DISABLED：停用）',
    `built_in` TINYINT NOT NULL DEFAULT 0 COMMENT '是否为系统内置角色（0：否；1：是）',
    `delete_flag` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记（0：未删除；1：已删除）',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `create_by` VARCHAR(32) NULL COMMENT '创建人ID',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `update_by` VARCHAR(32) NULL COMMENT '更新人ID',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_sys_role_code` (`role_code`),
    KEY `idx_sys_role_status` (`status`, `delete_flag`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统角色表';

CREATE TABLE IF NOT EXISTS `sys_permission` (
    `id` VARCHAR(32) NOT NULL COMMENT '主键ID',
    `permission_code` VARCHAR(100) NOT NULL COMMENT '权限编码',
    `permission_name` VARCHAR(100) NOT NULL COMMENT '权限名称',
    `module_name` VARCHAR(64) NOT NULL COMMENT '所属模块',
    `description` VARCHAR(255) NULL COMMENT '权限描述',
    `status` VARCHAR(20) NOT NULL DEFAULT 'ENABLED' COMMENT '状态（ENABLED：启用；DISABLED：停用）',
    `delete_flag` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记（0：未删除；1：已删除）',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `create_by` VARCHAR(32) NULL COMMENT '创建人ID',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `update_by` VARCHAR(32) NULL COMMENT '更新人ID',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_sys_permission_code` (`permission_code`),
    KEY `idx_sys_permission_status` (`status`, `delete_flag`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统权限表';

CREATE TABLE IF NOT EXISTS `sys_user_role` (
    `id` VARCHAR(32) NOT NULL COMMENT '主键ID',
    `user_id` VARCHAR(32) NOT NULL COMMENT '用户ID',
    `role_id` VARCHAR(32) NOT NULL COMMENT '角色ID',
    `delete_flag` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记（0：未删除；1：已删除）',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `create_by` VARCHAR(32) NULL COMMENT '创建人ID',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `update_by` VARCHAR(32) NULL COMMENT '更新人ID',
    PRIMARY KEY (`id`),
    KEY `idx_sys_user_role_user` (`user_id`, `delete_flag`),
    KEY `idx_sys_user_role_role` (`role_id`, `delete_flag`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关系表';

CREATE TABLE IF NOT EXISTS `sys_role_permission` (
    `id` VARCHAR(32) NOT NULL COMMENT '主键ID',
    `role_id` VARCHAR(32) NOT NULL COMMENT '角色ID',
    `permission_id` VARCHAR(32) NOT NULL COMMENT '权限ID',
    `delete_flag` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记（0：未删除；1：已删除）',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `create_by` VARCHAR(32) NULL COMMENT '创建人ID',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `update_by` VARCHAR(32) NULL COMMENT '更新人ID',
    PRIMARY KEY (`id`),
    KEY `idx_sys_role_permission_role` (`role_id`, `delete_flag`),
    KEY `idx_sys_role_permission_permission` (`permission_id`, `delete_flag`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关系表';

CREATE TABLE IF NOT EXISTS `sys_operation_log` (
    `id` VARCHAR(32) NOT NULL COMMENT '主键ID',
    `log_type` VARCHAR(20) NOT NULL COMMENT '日志类型（LOGIN：登录；OPERATION：业务操作；SECURITY：安全事件）',
    `module_name` VARCHAR(64) NOT NULL COMMENT '所属模块',
    `action_name` VARCHAR(255) NOT NULL COMMENT '操作名称',
    `resource_type` VARCHAR(64) NULL COMMENT '操作资源类型',
    `resource_id` VARCHAR(64) NULL COMMENT '操作资源ID',
    `operator_id` VARCHAR(32) NULL COMMENT '操作人ID',
    `operator_name` VARCHAR(64) NULL COMMENT '操作人名称',
    `request_method` VARCHAR(16) NULL COMMENT 'HTTP请求方法',
    `request_path` VARCHAR(255) NULL COMMENT '请求路径',
    `ip_address` VARCHAR(64) NULL COMMENT '客户端IP地址',
    `user_agent` VARCHAR(500) NULL COMMENT '客户端User-Agent',
    `result_status` VARCHAR(20) NOT NULL COMMENT '操作结果（SUCCESS：成功；FAILED：失败）',
    `error_message` VARCHAR(500) NULL COMMENT '截断后的失败原因',
    `duration_ms` BIGINT NOT NULL DEFAULT 0 COMMENT '执行耗时（毫秒）',
    `delete_flag` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记（0：未删除；1：已删除）',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `create_by` VARCHAR(32) NULL COMMENT '创建人ID',
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `update_by` VARCHAR(32) NULL COMMENT '更新人ID',
    PRIMARY KEY (`id`),
    KEY `idx_sys_operation_log_time` (`create_time`, `delete_flag`),
    KEY `idx_sys_operation_log_operator` (`operator_name`, `create_time`),
    KEY `idx_sys_operation_log_type` (`log_type`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统操作审计日志表';
