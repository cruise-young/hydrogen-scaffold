package com.hydrogen.core.system.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hydrogen.core.system.entity.SysRolePermissionEntity;
import com.hydrogen.core.system.mapper.SysRolePermissionMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class SysRolePermissionRepository extends ServiceImpl<SysRolePermissionMapper, SysRolePermissionEntity> {

    public void removeByRoleId(String roleId) {
        remove(Wrappers.<SysRolePermissionEntity>lambdaQuery()
                .eq(SysRolePermissionEntity::getRoleId, roleId));
    }

    public List<String> findPermissionIdsByRoleId(String roleId) {
        return list(Wrappers.<SysRolePermissionEntity>lambdaQuery()
                .eq(SysRolePermissionEntity::getRoleId, roleId))
                .stream()
                .map(SysRolePermissionEntity::getPermissionId)
                .toList();
    }

    public boolean existsByRoleIdAndPermissionId(String roleId, String permissionId) {
        return count(Wrappers.<SysRolePermissionEntity>lambdaQuery()
                .eq(SysRolePermissionEntity::getRoleId, roleId)
                .eq(SysRolePermissionEntity::getPermissionId, permissionId)) > 0;
    }
}
