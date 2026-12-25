package com.hydrogen.core.system.service;

import com.hydrogen.core.infrastructure.api.ErrorCode;
import com.hydrogen.core.infrastructure.config.LoginSecurityProperties;
import com.hydrogen.core.infrastructure.exception.CommonException;
import com.hydrogen.core.system.service.impl.LoginAttemptServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LoginAttemptServiceTest {

    @Test
    @SuppressWarnings("unchecked")
    void firstFailureSetsWindowAndFifthFailureCreatesLock() {
        StringRedisTemplate redis = mock(StringRedisTemplate.class);
        ValueOperations<String, String> values = mock(ValueOperations.class);
        when(redis.opsForValue()).thenReturn(values);
        when(values.increment(anyString())).thenReturn(1L, 5L);
        when(values.setIfAbsent(anyString(), anyString(), any(Duration.class))).thenReturn(true);
        LoginSecurityProperties properties = properties();
        LoginAttemptService service = new LoginAttemptServiceImpl(redis, properties);

        assertThat(service.recordFailure(" Admin ")).isFalse();
        assertThat(service.recordFailure("admin")).isTrue();

        verify(redis).expire("test:failure:admin", Duration.ofMinutes(15));
        verify(values).setIfAbsent("test:lock:admin", "1", Duration.ofMinutes(15));
    }

    @Test
    void lockedAccountIsRejected() {
        StringRedisTemplate redis = mock(StringRedisTemplate.class);
        when(redis.hasKey("test:lock:admin")).thenReturn(true);
        LoginAttemptService service = new LoginAttemptServiceImpl(redis, properties());

        assertThatThrownBy(() -> service.assertAllowed("ADMIN"))
                .isInstanceOf(CommonException.class)
                .extracting("errorCode").isEqualTo(ErrorCode.LOGIN_LOCKED);
    }

    private LoginSecurityProperties properties() {
        LoginSecurityProperties properties = new LoginSecurityProperties();
        properties.setMaxFailures(5);
        properties.setFailureWindow(Duration.ofMinutes(15));
        properties.setLockDuration(Duration.ofMinutes(15));
        properties.setRedisKeyPrefix("test:");
        return properties;
    }
}
