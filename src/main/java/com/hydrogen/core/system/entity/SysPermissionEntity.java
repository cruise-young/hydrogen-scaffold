package com.hydrogen.core.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hydrogen.core.infrastructure.model.BaseEntity;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@TableName("sys_permission")
public class SysPermissionEntity extends BaseEntity {

    /** 权限编码。 */
    private String permissionCode;
    /** 权限名称。 */
    private String permissionName;
    /** 所属模块。 */
    private String moduleName;
    /** 权限描述。 */
    private String description;
    /** 状态：ENABLED-启用，DISABLED-停用。 */
    private String status;
}
