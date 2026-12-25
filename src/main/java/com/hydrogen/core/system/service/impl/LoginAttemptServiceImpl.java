package com.hydrogen.core.system.service.impl;

import com.hydrogen.core.infrastructure.api.ErrorCode;
import com.hydrogen.core.infrastructure.config.LoginSecurityProperties;
import com.hydrogen.core.infrastructure.exception.CommonException;
import com.hydrogen.core.system.service.LoginAttemptService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Locale;

/** 使用 Redis 原子操作实现登录失败计数与临时锁定。 */
@Service
@RequiredArgsConstructor
public class LoginAttemptServiceImpl implements LoginAttemptService {

    private final StringRedisTemplate redisTemplate;
    private final LoginSecurityProperties properties;

    @Override
    public void assertAllowed(String username) {
        if (Boolean.TRUE.equals(redisTemplate.hasKey(lockKey(username)))) {
            throw CommonException.instance(ErrorCode.LOGIN_LOCKED);
        }
    }

    @Override
    public boolean recordFailure(String username) {
        String failureKey = failureKey(username);
        Long failureCount = redisTemplate.opsForValue().increment(failureKey);
        if (failureCount != null && failureCount == 1L) {
            redisTemplate.expire(failureKey, properties.getFailureWindow());
        }
        if (failureCount == null || failureCount < properties.getMaxFailures()) {
            return false;
        }
        Boolean locked = redisTemplate.opsForValue()
                .setIfAbsent(lockKey(username), "1", properties.getLockDuration());
        redisTemplate.delete(failureKey);
        return Boolean.TRUE.equals(locked);
    }

    @Override
    public void clear(String username) {
        redisTemplate.delete(failureKey(username));
        redisTemplate.delete(lockKey(username));
    }

    private String failureKey(String username) {
        return properties.getRedisKeyPrefix() + "failure:" + normalize(username);
    }

    private String lockKey(String username) {
        return properties.getRedisKeyPrefix() + "lock:" + normalize(username);
    }

    private String normalize(String username) {
        return username == null ? "" : username.trim().toLowerCase(Locale.ROOT);
    }
}
