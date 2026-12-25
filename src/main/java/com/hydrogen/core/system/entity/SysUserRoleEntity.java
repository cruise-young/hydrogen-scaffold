package com.hydrogen.core.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hydrogen.core.infrastructure.model.BaseEntity;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@TableName("sys_user_role")
public class SysUserRoleEntity extends BaseEntity {

    /** 用户ID。 */
    private String userId;
    /** 角色ID。 */
    private String roleId;
}
