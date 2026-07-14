# Time Core Backend

后端使用 Spring Boot + Spring Data JPA，数据存储使用 PostgreSQL。项目结构参考 `interview-guide` 的 `app` 模块。

## 1. 启动数据库

在项目根目录执行：

```powershell
docker compose -f docker-compose.dev.yml up -d
```

数据库默认连接信息：

```text
host: localhost
port: 5432
database: time_core
user: postgres
password: password
```

## 2. 启动后端

数据库启动成功后，执行：

```powershell
.\gradlew.bat :app:bootRun
```

后端默认端口：

```text
http://localhost:8080
```

## 3. 验证接口

健康检查：

```text
http://localhost:8080/api/system/health
```

日程列表：

```text
http://localhost:8080/api/schedules
```

## 4. 数据库表

初始化脚本在：

```text
docker/postgres/init.sql
```

容器第一次创建数据库卷时会自动执行。开发阶段也开启了 JPA 自动更新表结构：

```yaml
spring.jpa.hibernate.ddl-auto: update
```

这适合学习和开发阶段使用；正式上线时一般会改成 Flyway/Liquibase 这类迁移工具。
