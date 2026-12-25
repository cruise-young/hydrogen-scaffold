package com.hydrogen.core.system.model;

/** 由代码维护的权限目录项。 */
public record PermissionDefinition(
        /** 权限编码。 */ String code,
        /** 权限名称。 */ String name,
        /** 所属模块。 */ String module,
        /** 权限描述。 */ String description) {
}
