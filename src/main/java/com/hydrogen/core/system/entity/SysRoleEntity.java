package com.hydrogen.core.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hydrogen.core.infrastructure.model.BaseEntity;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@TableName("sys_role")
public class SysRoleEntity extends BaseEntity {

    /** 角色编码。 */
    private String roleCode;
    /** 角色名称。 */
    private String roleName;
    /** 角色描述。 */
    private String description;
    /** 状态：ENABLED-启用，DISABLED-停用。 */
    private String status;
    /** 是否为系统内置角色：0-否，1-是。 */
    private Integer builtIn;
}
