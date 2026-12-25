package com.hydrogen.core.system.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hydrogen.core.system.entity.SysUserRoleEntity;
import com.hydrogen.core.system.mapper.SysUserRoleMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class SysUserRoleRepository extends ServiceImpl<SysUserRoleMapper, SysUserRoleEntity> {

    public void removeByUserId(String userId) {
        remove(Wrappers.<SysUserRoleEntity>lambdaQuery()
                .eq(SysUserRoleEntity::getUserId, userId));
    }

    public boolean existsByRoleId(String roleId) {
        return count(Wrappers.<SysUserRoleEntity>lambdaQuery()
                .eq(SysUserRoleEntity::getRoleId, roleId)) > 0;
    }

    public List<String> findUserIdsByRoleId(String roleId) {
        return list(Wrappers.<SysUserRoleEntity>lambdaQuery()
                .eq(SysUserRoleEntity::getRoleId, roleId))
                .stream()
                .map(SysUserRoleEntity::getUserId)
                .distinct()
                .toList();
    }
}
