package com.hydrogen.core.infrastructure.monitoring;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

@Component
public class SystemMetrics {

    private final Counter loginFailures;
    private final Counter accountLocks;
    private final Counter permissionDenials;
    private final Counter forcedLogouts;
    private final Counter auditWriteFailures;

    public SystemMetrics(MeterRegistry registry) {
        loginFailures = counter(registry, "security.login.failures", "登录失败次数");
        accountLocks = counter(registry, "security.account.locks", "账号临时锁定次数");
        permissionDenials = counter(registry, "security.permission.denials", "权限拒绝次数");
        forcedLogouts = counter(registry, "security.session.forced.logouts", "强制下线次数");
        auditWriteFailures = counter(registry, "system.audit.write.failures", "审计日志写入失败次数");
    }

    public void recordLoginFailure() {
        loginFailures.increment();
    }

    public void recordAccountLock() {
        accountLocks.increment();
    }

    public void recordPermissionDenial() {
        permissionDenials.increment();
    }

    public void recordForcedLogout() {
        forcedLogouts.increment();
    }

    public void recordAuditWriteFailure() {
        auditWriteFailures.increment();
    }

    private Counter counter(MeterRegistry registry, String name, String description) {
        return Counter.builder(name).description(description).register(registry);
    }
}
