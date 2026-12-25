package com.hydrogen.core.system.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hydrogen.core.infrastructure.api.PageQuery;
import com.hydrogen.core.system.entity.SysUserEntity;
import com.hydrogen.core.system.mapper.SysUserMapper;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.List;

@Repository
public class SysUserRepository extends ServiceImpl<SysUserMapper, SysUserEntity> {

    public SysUserEntity findByUsername(String username) {
        return getOne(Wrappers.<SysUserEntity>lambdaQuery()
                .eq(SysUserEntity::getUsername, username)
                .last("limit 1"));
    }

    public boolean existsByUsername(String username) {
        return count(Wrappers.<SysUserEntity>lambdaQuery()
                .eq(SysUserEntity::getUsername, username)) > 0;
    }

    public IPage<SysUserEntity> findPage(PageQuery pageQuery, String keyword, String status) {
        var wrapper = Wrappers.<SysUserEntity>lambdaQuery()
                .and(StringUtils.hasText(keyword), query -> query
                        .like(SysUserEntity::getUsername, keyword)
                        .or().like(SysUserEntity::getRealName, keyword))
                .eq(StringUtils.hasText(status), SysUserEntity::getStatus, status)
                .orderByAsc(SysUserEntity::getRealName);
        return page(new Page<>(pageQuery.pageNo(), pageQuery.pageSize()), wrapper);
    }

    public List<String> findRoleCodes(String userId) {
        return baseMapper.selectRoleCodes(userId);
    }

    public List<String> findPermissionCodes(String userId) {
        return baseMapper.selectPermissionCodes(userId);
    }
}
