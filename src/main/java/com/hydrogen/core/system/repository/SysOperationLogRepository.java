package com.hydrogen.core.system.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hydrogen.core.system.dto.AuditLogQuery;
import com.hydrogen.core.system.entity.SysOperationLogEntity;
import com.hydrogen.core.system.mapper.SysOperationLogMapper;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.List;

@Repository
public class SysOperationLogRepository extends ServiceImpl<SysOperationLogMapper, SysOperationLogEntity> {

    public List<SysOperationLogEntity> findRecent(
            String logType,
            String operatorName,
            String keyword,
            int limit) {
        var wrapper = Wrappers.<SysOperationLogEntity>lambdaQuery()
                .eq(StringUtils.hasText(logType), SysOperationLogEntity::getLogType, logType)
                .eq(StringUtils.hasText(operatorName), SysOperationLogEntity::getOperatorName, operatorName)
                .and(StringUtils.hasText(keyword), query -> query
                        .like(SysOperationLogEntity::getOperatorName, keyword)
                        .or().like(SysOperationLogEntity::getModuleName, keyword)
                        .or().like(SysOperationLogEntity::getActionName, keyword))
                .orderByDesc(SysOperationLogEntity::getCreateTime)
                .last("limit " + normalizeLimit(limit));
        return list(wrapper);
    }

    public IPage<SysOperationLogEntity> findPage(AuditLogQuery query) {
        return page(new Page<>(query.page().pageNo(), query.page().pageSize()), buildQuery(query));
    }

    public List<SysOperationLogEntity> findForExport(AuditLogQuery query, int limit) {
        return list(buildQuery(query).last("limit " + normalizeExportLimit(limit)));
    }

    public int deleteExpiredBatch(java.time.LocalDateTime cutoff, int batchSize) {
        return baseMapper.deleteExpiredBatch(cutoff, Math.max(1, Math.min(batchSize, 10_000)));
    }

    private LambdaQueryWrapper<SysOperationLogEntity> buildQuery(AuditLogQuery query) {
        return Wrappers.<SysOperationLogEntity>lambdaQuery()
                .eq(StringUtils.hasText(query.logType()), SysOperationLogEntity::getLogType, query.logType())
                .eq(StringUtils.hasText(query.operatorName()), SysOperationLogEntity::getOperatorName, query.operatorName())
                .and(StringUtils.hasText(query.keyword()), wrapper -> wrapper
                        .like(SysOperationLogEntity::getOperatorName, query.keyword())
                        .or().like(SysOperationLogEntity::getModuleName, query.keyword())
                        .or().like(SysOperationLogEntity::getActionName, query.keyword())
                        .or().like(SysOperationLogEntity::getResourceId, query.keyword()))
                .ge(query.startTime() != null, SysOperationLogEntity::getCreateTime, query.startTime())
                .le(query.endTime() != null, SysOperationLogEntity::getCreateTime, query.endTime())
                .orderByDesc(SysOperationLogEntity::getCreateTime);
    }

    private int normalizeLimit(int limit) {
        return Math.max(1, Math.min(limit, 200));
    }

    private int normalizeExportLimit(int limit) {
        return Math.max(1, Math.min(limit, 100_000));
    }
}
