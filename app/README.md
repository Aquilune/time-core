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

## 5. AI 配置

更详细的 Spring AI 学习文档见：

```text
docs/spring-ai-guide.md
```

AI 公共能力放在：

```text
app/src/main/java/com/timecore/common/ai
app/src/main/java/com/timecore/common/config/LlmProviderProperties.java
```

结构参考 `interview-guide`：

- `LlmProviderProperties`：读取 `app.ai` 下的模型供应商配置。
- `ApiPathResolver`：统一处理 OpenAI 兼容接口地址，自动补 `/v1`，并创建 OpenAI client。
- `LlmProviderRegistry`：按 providerId 创建并缓存 `ChatClient`。
- `StructuredOutputInvoker`：调用大模型并把 JSON 结构化转换成 Java DTO，失败时自动重试。
- `PromptSecurityConstants`：保存 Prompt 注入防护和资料边界说明。

默认关闭 AI：

```properties
AI_ENABLED=false
```

关闭时，学习计划会使用本地规则生成，方便没有 API Key 时继续开发和测试。
本地开发推荐在项目根目录 `.env` 中填写 API Key；`./gradlew.bat :app:bootRun` 会自动读取 `.env`。
开启时，配置 API Key：

```properties
AI_ENABLED=true
AI_DEFAULT_PROVIDER=openai
OPENAI_BASE_URL=https://api.openai.com
OPENAI_API_KEY=你的_API_KEY
OPENAI_MODEL=gpt-4.1-mini
OPENAI_TEMPERATURE=0.2
```

也可以切到 DeepSeek 这类 OpenAI 兼容接口：

```properties
AI_ENABLED=true
AI_DEFAULT_PROVIDER=deepseek
DEEPSEEK_BASE_URL=https://api.deepseek.com
DEEPSEEK_API_KEY=你的_API_KEY
DEEPSEEK_MODEL=deepseek-chat
DEEPSEEK_TEMPERATURE=0.2
```

如果使用阿里云百炼 DashScope：

```properties
AI_ENABLED=true
AI_DEFAULT_PROVIDER=dashscope
DASHSCOPE_BASE_URL=https://dashscope.aliyuncs.com/compatible-mode/v1
DASHSCOPE_API_KEY=你的百炼_API_KEY
DASHSCOPE_MODEL=qwen-plus
DASHSCOPE_TEMPERATURE=0.2
```

## 6. 学习资料上传大小

AI 学习计划支持上传较大的资料文件，默认上传上限为 1GB：

```properties
MAX_UPLOAD_FILE_SIZE=1GB
MAX_UPLOAD_REQUEST_SIZE=1GB
```

为了避免大文件解析时占用过多内存，Tika 默认最多提取 10MB 文本：

```properties
AI_PLAN_MAX_EXTRACTED_TEXT_CHARS=10485760
```

达到文本提取上限时不会报错，系统会使用已提取的前半部分内容继续生成学习计划。
