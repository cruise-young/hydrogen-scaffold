package com.hydrogen.core.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hydrogen.core.infrastructure.model.BaseEntity;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@TableName("sys_role_permission")
public class SysRolePermissionEntity extends BaseEntity {

    /** 角色ID。 */
    private String roleId;
    /** 权限ID。 */
    private String permissionId;
}
