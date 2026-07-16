# Time Core

Time Core 是一个面向个人成长和学习管理的日程管理系统。从“日程管理”出发，逐步扩展出每日任务打卡、个人主页、社区分享，以及基于 AI 的学习计划生成能力。本项目是一次 vibe coding 实践。

## 功能特性

- 日程管理
  - 创建、查看、修改、删除日程。
  - 日历视图展示日程。
  - 支持同一时段多个日程的展示和详情查看。
  - 支持完成状态切换。

- 每日任务
  - 创建、修改、删除每日任务。
  - 每日打卡和取消打卡。
  - 连续打卡天数统计。
  - 打卡日历展示，已打卡、未打卡、未开始状态区分。
  - 连续打卡奖励断电保护卡，支持补签。
  - 早上 7 点未完成任务提醒。

- 个人主页
  - 基本信息编辑。
  - 性别、年龄、电话、邮箱、学校或公司、学历等社交信息展示。
  - 个人规划、目标、经历、技能和自信展示。

- 社区分享
  - 用于展示计划、方法、复盘和成长内容。
  - 当前是前端展示基础版本，后续可扩展为真实发布、评论、点赞系统。

- AI 学习计划
  - 上传 PDF、Markdown、Word、TXT 等学习资料。
  - AI 根据资料和学习目标生成分天学习计划。
  - 支持 OpenAI、DeepSeek、阿里云百炼 DashScope 等 OpenAI-compatible Provider。
  - 支持学习计划列表管理。
  - 支持查看、编辑、删除 AI 生成的学习计划。
  - 支持一键应用到日程。
  - 可选创建一个每日任务：`学习《文档名》`。
  - 大文件上传默认支持 1GB，文本提取和 AI 输入会做安全截断。

## 界面预览

### 日程管理

![日程管理](docs/images/time-core-schedule.png)

### AI 学习计划

![AI 学习计划](docs/images/time-core-ai-plans.png)

### 个人主页

![个人主页](docs/images/time-core-profile.png)

### 社区分享

![社区分享](docs/images/time-core-community.png)

## 技术栈

### 后端

- Spring Boot 4.1
- PostgreSQL
- Spring AI 2.0

### 前端

- React 18
- TypeScript

## 项目结构

```text
time-core
├── app/                         # Spring Boot 后端
│   ├── src/main/java/com/timecore
│   │   ├── common/              # 通用返回、异常、AI 公共能力
│   │   └── modules/             # 业务模块
│   │       ├── schedule/        # 日程、每日任务、提醒
│   │       ├── profile/         # 个人主页
│   │       └── aiplan/          # AI 学习计划
│   └── src/main/resources
│       ├── application.yml      # 后端配置
│       └── prompts/             # AI Prompt 模板
├── frontend/                    # React 前端
│   └── src
│       ├── api/                 # 接口封装
│       ├── components/          # 组件
│       ├── pages/               # 页面
│       ├── hooks/               # Hooks
│       └── types/               # TypeScript 类型
├── docker/                      # 数据库初始化脚本
├── docs/                        # 学习文档
├── docker-compose.dev.yml       # 本地开发数据库
├── .env.example                 # 环境变量模板
└── README.md
```

## 快速开始

### 1. 准备环境

建议安装：

- JDK 21
- Node.js 20+
- pnpm 10+
- Docker Desktop
- PostgreSQL 客户端或 MySQL Workbench 兼容数据库查看工具

启用 pnpm：

```powershell
corepack enable
corepack prepare pnpm@10.26.2 --activate
```

### 2. 配置环境变量

复制环境变量模板：

```powershell
copy .env.example .env
```

常用配置：

```properties
POSTGRES_HOST=localhost
POSTGRES_PORT=5432
POSTGRES_DB=time_core
POSTGRES_USER=postgres
POSTGRES_PASSWORD=password

AI_ENABLED=false
AI_DEFAULT_PROVIDER=openai
```

如果要测试阿里云百炼 DashScope：

```properties
AI_ENABLED=true
AI_DEFAULT_PROVIDER=dashscope
DASHSCOPE_BASE_URL=https://dashscope.aliyuncs.com/compatible-mode/v1
DASHSCOPE_API_KEY=你的百炼_API_KEY
DASHSCOPE_MODEL=qwen-plus
DASHSCOPE_TEMPERATURE=0.2
```

如果要测试 OpenAI：

```properties
AI_ENABLED=true
AI_DEFAULT_PROVIDER=openai
OPENAI_BASE_URL=https://api.openai.com
OPENAI_API_KEY=你的_OPENAI_API_KEY
OPENAI_MODEL=gpt-4.1-mini
OPENAI_TEMPERATURE=0.2
```

如果要测试 DeepSeek：

```properties
AI_ENABLED=true
AI_DEFAULT_PROVIDER=deepseek
DEEPSEEK_BASE_URL=https://api.deepseek.com
DEEPSEEK_API_KEY=你的_DEEPSEEK_API_KEY
DEEPSEEK_MODEL=deepseek-chat
DEEPSEEK_TEMPERATURE=0.2
```

### 3. 启动数据库

在项目根目录执行：

```powershell
docker compose -f docker-compose.dev.yml up -d
```

默认数据库连接：

```text
host: localhost
port: 5432
database: time_core
user: postgres
password: password
```

### 4. 启动后端

```powershell
.\gradlew.bat :app:bootRun
```

后端默认地址：

```text
http://localhost:8080
```

健康检查：

```text
http://localhost:8080/api/system/health
```

### 5. 启动前端

```powershell
cd frontend
pnpm install
pnpm dev
```

默认访问：

```text
http://localhost:5174
```

前端会把 `/api` 请求代理到后端 `http://localhost:8080`。

## 后续计划

- 接入用户登录和多用户数据隔离。
- 社区分享改为真实发布系统。
- AI 学习计划支持 RAG 和资料问答。
- 增加计划复盘、周报生成、日程冲突检测。
- 增加单元测试和端到端测试。
- 使用 Flyway 或 Liquibase 管理数据库迁移。
