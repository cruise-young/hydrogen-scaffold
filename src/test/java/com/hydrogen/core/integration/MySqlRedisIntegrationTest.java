package com.hydrogen.core.integration;

import cn.dev33.satoken.SaManager;
import com.hydrogen.core.infrastructure.redis.PrefixedSaTokenDao;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest(properties = {
        "spring.sql.init.mode=always",
        "spring.sql.init.schema-locations=file:sql/mysql/001_schema.sql",
        "app.bootstrap.enabled=true",
        "app.bootstrap.admin-username=integration-admin",
        "app.bootstrap.admin-password=integration-password",
        "springdoc.api-docs.enabled=false",
        "springdoc.swagger-ui.enabled=false"
})
class MySqlRedisIntegrationTest {

    @Container
    static final MySQLContainer<?> MYSQL = new MySQLContainer<>(DockerImageName.parse("mysql:8.4"))
            .withDatabaseName("scaffold")
            .withUsername("scaffold")
            .withPassword("integration-password");

    @Container
    static final GenericContainer<?> REDIS = new GenericContainer<>(DockerImageName.parse("redis:8.4-alpine"))
            .withExposedPorts(6379);

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", MYSQL::getJdbcUrl);
        registry.add("spring.datasource.username", MYSQL::getUsername);
        registry.add("spring.datasource.password", MYSQL::getPassword);
        registry.add("spring.data.redis.host", REDIS::getHost);
        registry.add("spring.data.redis.port", () -> REDIS.getMappedPort(6379));
        registry.add("spring.data.redis.password", () -> "");
    }

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Test
    void initializesGenericRbacAndUsesRedisBackedSaTokenDao() {
        Integer userCount = jdbcTemplate.queryForObject(
                "select count(*) from sys_user where username = 'integration-admin' and delete_flag = 0",
                Integer.class);
        Integer permissionCount = jdbcTemplate.queryForObject(
                "select count(*) from sys_permission where delete_flag = 0",
                Integer.class);
        redisTemplate.opsForValue().set("integration:ping", "pong");

        assertThat(userCount).isEqualTo(1);
        assertThat(permissionCount).isEqualTo(16);
        assertThat(redisTemplate.opsForValue().get("integration:ping")).isEqualTo("pong");
        assertThat(SaManager.getSaTokenDao()).isInstanceOf(PrefixedSaTokenDao.class);
    }
}
