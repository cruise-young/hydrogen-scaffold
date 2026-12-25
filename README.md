# hyfrogen-scaffold

可复用的 Spring Boot 后端脚手架，内置认证、RBAC、审计、WebSocket、监控和常用基础设施，不包含具体项目的业务模型。

## 技术栈

- JDK 21、Spring Boot 3.5.16
- Sa-Token、Spring Data Redis / Lettuce
- MyBatis-Plus、MySQL 8
- SpringDoc OpenAPI
- Spring Boot Actuator、Micrometer Prometheus
- JUnit 5、Mockito、Testcontainers

## 内置能力

- 统一响应、全局异常、字符串 ID、逻辑删除和审计字段。
- 通用分页、参数校验、HTTP 链路日志、Trace ID 和敏感字段脱敏。
- Redis 会话、登录失败锁定、修改密码和在线用户管理。
- 用户、角色、权限管理，以及内置 `super_admin` 角色。
- 操作审计查询、CSV 导出和历史日志清理。
- STOMP WebSocket 鉴权与消息通道。
- OpenAPI、健康探针、Prometheus 指标和优雅停机。

## 项目结构

```text
src/main/java/com/hydrogen/core
├── business        # 新项目的业务模块入口
├── infrastructure  # 通用技术基础设施
└── system          # 认证、RBAC、会话与审计
```

后端依赖方向保持为：

```text
Controller -> Service -> Repository -> Mapper -> MySQL
                         |
                         +-> Redis
```

数据库操作统一经过 Repository；Entity 不直接作为接口请求或响应类型。

## 初始化配置

1. 创建一个空 MySQL 数据库，并在该数据库中执行 `sql/mysql/001_schema.sql`。
2. 复制环境变量示例并填写本地配置：

```bash
cp .env.example .env
set -a
source .env
set +a
```

`.env` 已被 Git 忽略。首次初始化需要把 `BOOTSTRAP_ENABLED` 设为 `true`，并配置至少 8 位的 `BOOTSTRAP_ADMIN_PASSWORD`。管理员创建完成后建议关闭初始化开关。

主要环境变量：

| 变量 | 默认值 | 说明 |
| --- | --- | --- |
| `APP_NAME` | Maven `artifactId` | 部署实例的应用名 |
| `APP_KEY_PREFIX` | `spring.application.name` | Redis 键名前缀 |
| `DB_HOST` / `DB_PORT` | `127.0.0.1` / `3306` | MySQL 地址 |
| `DB_NAME` | `scaffold` | MySQL 数据库名 |
| `DB_USERNAME` / `DB_PASSWORD` | `root` / 空 | MySQL 凭据 |
| `REDIS_HOST` / `REDIS_PORT` | `127.0.0.1` / `6379` | Redis 地址 |
| `REDIS_DATABASE` / `REDIS_PASSWORD` | `0` / 空 | Redis 库与密码 |
| `CORS_ALLOWED_ORIGINS` | 本地前端地址 | 允许跨域的来源列表 |

## 运行、测试与构建

```bash
mvn -s .mvn/central-settings.xml spring-boot:run
mvn -s .mvn/central-settings.xml clean test
mvn -s .mvn/central-settings.xml clean package
```

构建产物为 `target/hyfrogen-scaffold.jar`。Testcontainers 集成测试在 Docker 不可用时自动跳过，CI 应提供 Docker。

默认地址：

- 服务：`http://127.0.0.1:8080`
- OpenAPI：`http://127.0.0.1:8080/swagger-ui.html`
- 健康检查：`http://127.0.0.1:8080/actuator/health`
- Prometheus：`http://127.0.0.1:8080/actuator/prometheus`

生产环境启动：

```bash
java -Dspring.profiles.active=prod -jar target/hyfrogen-scaffold.jar
```

容器构建：

```bash
docker build -t hyfrogen-scaffold .
docker run --env-file .env -p 8080:8080 hyfrogen-scaffold
```

## 复用时更名

默认项目身份只维护在 `pom.xml` 的 `<artifactId>`。`project.name`、JAR 文件名和构建后的 `spring.application.name` 都由它派生，OpenAPI 标题、异步线程名和 Redis 键前缀再从应用名派生。

复制脚手架后通常只需：

1. 修改 `pom.xml` 中的 `<artifactId>`。
2. 按组织规范决定是否调整 `groupId` 和 Java 根包名。
3. 为新项目创建独立数据库，并通过环境变量配置连接信息。
4. 在部署环境中按需设置 `APP_NAME`；未设置时自动使用新的 `artifactId`。

如果修改 Java 根包名，需要同时调整 `@MapperScan` 和目录结构。业务代码放入 `business` 或新增独立业务包，避免把项目逻辑写进 `infrastructure` 与 `system`。

## API 约定

- 业务接口统一使用 `/api/v1/**`。
- WebSocket 端点为 `/api/v1/ws`。
- 普通响应使用 `R<T>`，成功码为 `0000`。
- 时间格式为 `yyyy-MM-dd HH:mm:ss`，时区为 `Asia/Shanghai`。
- 权限编码使用冒号分段，例如 `system:user:list`。
- OpenAPI 在默认环境开启，在 `prod` Profile 默认关闭。
