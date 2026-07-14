# Backend Database

后端数据库方案模仿 `interview-guide`：本地开发使用 Docker Compose 启动 PostgreSQL，Spring Boot 通过环境变量读取连接信息。

## 启动数据库

在项目根目录执行：

```powershell
docker compose -f docker-compose.dev.yml up -d
```

查看数据库状态：

```powershell
docker compose -f docker-compose.dev.yml ps
```

停止数据库：

```powershell
docker compose -f docker-compose.dev.yml down
```

如果想连数据一起清空：

```powershell
docker compose -f docker-compose.dev.yml down -v
```

## 默认连接信息

```text
host: localhost
port: 5432
database: time_core
user: postgres
password: password
```

后端默认会读取这些环境变量：

```text
POSTGRES_HOST
POSTGRES_PORT
POSTGRES_DB
POSTGRES_USER
POSTGRES_PASSWORD
```

如果没有设置环境变量，就使用上面的默认值。

## 启动后端

先启动 PostgreSQL，再启动 Spring Boot：

```powershell
.\gradlew.bat :app:bootRun
```

健康检查：

```text
http://localhost:8080/api/system/health
```

日程接口：

```text
http://localhost:8080/api/schedules
```

## 表结构初始化

初始化脚本在：

```text
docker/postgres/init.sql
```

PostgreSQL 容器首次创建数据卷时会自动执行该脚本。后端也开启了 `spring.jpa.hibernate.ddl-auto=update`，开发阶段即使新增实体字段，也会尝试自动更新表结构。
