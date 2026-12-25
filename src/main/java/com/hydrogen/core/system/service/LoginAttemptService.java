package com.hydrogen.core.system.service;

/** 管理登录失败计数和临时锁定状态。 */
public interface LoginAttemptService {

    void assertAllowed(String username);

    /**
     * 原子增加失败次数。
     *
     * @return {@code true} 表示本次请求首次建立了锁定窗口
     */
    boolean recordFailure(String username);

    void clear(String username);
}
