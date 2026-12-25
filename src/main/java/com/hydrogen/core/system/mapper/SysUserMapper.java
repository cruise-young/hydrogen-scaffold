package com.hydrogen.core.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hydrogen.core.system.entity.SysUserEntity;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface SysUserMapper extends BaseMapper<SysUserEntity> {

    @Select("""
            select r.role_code
              from sys_role r
              join sys_user_role ur on ur.role_id = r.id and ur.delete_flag = 0
             where ur.user_id = #{userId}
               and r.delete_flag = 0
               and r.status = 'ENABLED'
             order by r.role_code
            """)
    List<String> selectRoleCodes(@Param("userId") String userId);

    @Select("""
            select distinct p.permission_code
              from sys_permission p
              join sys_role_permission rp on rp.permission_id = p.id and rp.delete_flag = 0
              join sys_user_role ur on ur.role_id = rp.role_id and ur.delete_flag = 0
             where ur.user_id = #{userId}
               and p.delete_flag = 0
               and p.status = 'ENABLED'
               and exists (
                   select 1 from sys_role r
                    where r.id = rp.role_id
                      and r.delete_flag = 0
                      and r.status = 'ENABLED'
               )
             order by p.permission_code
            """)
    List<String> selectPermissionCodes(@Param("userId") String userId);
}
