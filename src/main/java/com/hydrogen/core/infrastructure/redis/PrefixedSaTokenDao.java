package com.hydrogen.core.infrastructure.redis;

import cn.dev33.satoken.dao.SaTokenDaoForRedisTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.List;

/** 为 Sa-Token 的全部 Redis 数据增加应用前缀，避免共享 Redis 时键名冲突。 */
@Primary
@Component
public class PrefixedSaTokenDao extends SaTokenDaoForRedisTemplate {

    @Value("${app.redis.sa-token-key-prefix:application:sa-token:}")
    private String keyPrefix;

    @Override
    public String wrapKey(String key) {
        return keyPrefix + key;
    }

    @Override
    public List<String> searchData(String prefix, String keyword, int start, int size, boolean sortType) {
        return super.searchData(prefix, keyword, start, size, sortType).stream()
                .map(key -> key.startsWith(keyPrefix) ? key.substring(keyPrefix.length()) : key)
                .toList();
    }
}
