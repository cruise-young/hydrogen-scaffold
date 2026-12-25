package com.hydrogen.core.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.hydrogen.core.infrastructure.model.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@TableName("sys_user")
public class SysUserEntity extends BaseEntity {

    /** 登录账号。 */
    private String username;
    /** 密码哈希值。 */
    private String password;
    /** 真实姓名。 */
    private String realName;
    /** 状态：ENABLED-启用，DISABLED-停用。 */
    private String status;
    /** 最后登录时间。 */
    private LocalDateTime lastLoginTime;
}
