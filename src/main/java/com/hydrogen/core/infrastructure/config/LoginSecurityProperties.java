package com.hydrogen.core.infrastructure.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app.security.login")
public class LoginSecurityProperties {

    /** 失败次数达到该值后临时锁定账号。 */
    private int maxFailures = 5;
    /** 失败计数窗口。 */
    private Duration failureWindow = Duration.ofMinutes(15);
    /** 临时锁定时长。 */
    private Duration lockDuration = Duration.ofMinutes(15);
    /** Redis 键前缀。 */
    private String redisKeyPrefix = "application:auth:login:";
}
