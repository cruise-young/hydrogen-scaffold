package com.hydrogen.core.system.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hydrogen.core.system.entity.SysPermissionEntity;
import com.hydrogen.core.system.mapper.SysPermissionMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class SysPermissionRepository extends ServiceImpl<SysPermissionMapper, SysPermissionEntity> {

    public List<SysPermissionEntity> findEnabled() {
        return list(Wrappers.<SysPermissionEntity>lambdaQuery()
                .eq(SysPermissionEntity::getStatus, "ENABLED")
                .orderByAsc(SysPermissionEntity::getModuleName)
                .orderByAsc(SysPermissionEntity::getPermissionCode));
    }

    public SysPermissionEntity findByCode(String permissionCode) {
        return getOne(Wrappers.<SysPermissionEntity>lambdaQuery()
                .eq(SysPermissionEntity::getPermissionCode, permissionCode)
                .last("limit 1"));
    }
}
