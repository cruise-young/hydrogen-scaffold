package com.hydrogen.core.system.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hydrogen.core.infrastructure.api.PageQuery;
import com.hydrogen.core.system.entity.SysRoleEntity;
import com.hydrogen.core.system.mapper.SysRoleMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class SysRoleRepository extends ServiceImpl<SysRoleMapper, SysRoleEntity> {

    public SysRoleEntity findByCode(String roleCode) {
        return getOne(Wrappers.<SysRoleEntity>lambdaQuery()
                .eq(SysRoleEntity::getRoleCode, roleCode)
                .last("limit 1"));
    }

    public List<SysRoleEntity> findAllOrderByCode() {
        return list(Wrappers.<SysRoleEntity>lambdaQuery()
                .orderByAsc(SysRoleEntity::getRoleCode));
    }

    public IPage<SysRoleEntity> findPage(PageQuery pageQuery, String keyword, String status) {
        var wrapper = Wrappers.<SysRoleEntity>lambdaQuery()
                .and(org.springframework.util.StringUtils.hasText(keyword), query -> query
                        .like(SysRoleEntity::getRoleCode, keyword)
                        .or().like(SysRoleEntity::getRoleName, keyword))
                .eq(org.springframework.util.StringUtils.hasText(status), SysRoleEntity::getStatus, status)
                .orderByAsc(SysRoleEntity::getRoleCode);
        return page(new Page<>(pageQuery.pageNo(), pageQuery.pageSize()), wrapper);
    }

    public boolean existsByCode(String roleCode) {
        return count(Wrappers.<SysRoleEntity>lambdaQuery()
                .eq(SysRoleEntity::getRoleCode, roleCode)) > 0;
    }
}
