package com.hydrogen.core.system.service;

import com.hydrogen.core.system.repository.SysOperationLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class AuditRetentionJob {

    private final SysOperationLogRepository operationLogRepository;

    @Value("${app.audit.retention-days:180}")
    private int retentionDays;

    @Value("${app.audit.cleanup-batch-size:1000}")
    private int batchSize;

    @Scheduled(cron = "${app.audit.cleanup-cron:0 20 3 * * ?}", zone = "Asia/Shanghai")
    public void cleanup() {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(Math.max(1, retentionDays));
        int normalizedBatchSize = Math.max(1, Math.min(batchSize, 10_000));
        int total = 0;
        try {
            int deleted;
            do {
                deleted = operationLogRepository.deleteExpiredBatch(cutoff, normalizedBatchSize);
                total += deleted;
            } while (deleted == normalizedBatchSize);
            if (total > 0) {
                log.info("已清理过期审计日志 count={}, cutoff={}", total, cutoff);
            }
        } catch (Exception exception) {
            log.warn("清理过期审计日志失败: {}", exception.getMessage());
        }
    }
}
