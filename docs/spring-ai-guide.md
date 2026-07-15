# Spring AI ：Time Core AI 学习计划模块

## 1. AI 功能介绍

当前功能是：用户上传 PDF、Markdown、Word 等学习资料，后端解析文本，再让 AI 生成学习计划，最后用户可以一键把计划应用到日程管理中。

完整链路：

```text
前端上传资料
  -> AiLearningPlanController
  -> LearningDocumentParseService 解析文件文本
  -> LearningPlanGenerateService 生成学习计划
  -> LlmProviderRegistry 获取 Spring AI ChatClient
  -> StructuredOutputInvoker 调用模型并转成 Java DTO
  -> 保存 LearningPlanEntity / LearningPlanItemEntity
  -> 前端预览
  -> LearningPlanApplyService 一键应用到日程
```

## 2. Spring AI 核心对象

### ChatModel

`ChatModel` 表示一个真正的大模型客户端。当前项目用的是：

```java
OpenAiChatModel
```

它可以连接 OpenAI，也可以连接 DeepSeek 等 OpenAI 兼容接口。

### ChatClient

`ChatClient` 是 Spring AI 更推荐在业务层使用的调用门面。它把请求写成链式 API：

```java
String content = chatClient.prompt()
        .system(systemPrompt)
        .user(userPrompt)
        .call()
        .content();
```

含义是：

- `prompt()`：开始构造一次模型请求。
- `system(...)`：放系统指令，告诉模型角色、任务、输出格式。
- `user(...)`：放用户输入或业务数据。
- `call()`：发起同步调用。
- `content()`：取出模型返回的文本。

### ChatOptions

`ChatOptions` 表示模型参数。当前项目使用：

```java
OpenAiChatOptions.builder()
        .model(config.getModel())
        .temperature(config.getTemperature())
        .build();
```

常用参数：

- `model`：模型名，比如 `gpt-4.1-mini`、`deepseek-chat`。
- `temperature`：随机性。结构化输出建议设置低一点，比如 `0.2`。

### BeanOutputConverter

`BeanOutputConverter` 是 Spring AI 的结构化输出工具。它做两件事：

1. 根据 Java 类生成“模型应该返回什么 JSON 结构”的格式说明。
2. 把模型返回的 JSON 文本转换成 Java 对象。

本项目示例：

```java
BeanOutputConverter<LearningPlanAiResult> converter =
        new BeanOutputConverter<>(LearningPlanAiResult.class);

String format = converter.getFormat();
LearningPlanAiResult result = converter.convert(content);
```

## 3. 本项目 AI 代码架构

### common/config/LlmProviderProperties.java

作用：读取 `application.yml` 中的 `app.ai` 配置。

对应配置：

```yaml
app:
  ai:
    enabled: ${AI_ENABLED:false}
    default-provider: ${AI_DEFAULT_PROVIDER:openai}
    providers:
      openai:
        base-url: ${OPENAI_BASE_URL:https://api.openai.com}
        api-key: ${OPENAI_API_KEY:}
        model: ${OPENAI_MODEL:gpt-4.1-mini}
        temperature: ${OPENAI_TEMPERATURE:0.2}
```

学习重点：

- Spring Boot 会把 `app.ai.enabled` 绑定到 `enabled` 字段。
- `providers.openai` 会进入 `Map<String, ProviderConfig>`。
- 这样业务代码不用直接读环境变量。

### common/ai/ApiPathResolver.java

作用：创建 OpenAI Java SDK 的 `OpenAIClient`。

为什么需要它：

- Spring AI 的 `OpenAiChatModel` 底层需要 HTTP client。
- OpenAI、DeepSeek 等服务地址格式略有不同。
- 统一在这里处理 `/v1` 和超时设置。

### common/ai/LlmProviderRegistry.java

作用：根据 provider 配置创建并缓存 `ChatClient`。

核心代码：

```java
OpenAIClient openAiClient = ApiPathResolver.buildOpenAiClient(baseUrl, apiKey);

OpenAiChatModel chatModel = OpenAiChatModel.builder()
        .openAiClient(openAiClient)
        .openAiClientAsync(openAiClient.async())
        .options(options)
        .build();

return ChatClient.builder(chatModel).build();
```

学习重点：

- 业务模块不直接创建 `OpenAiChatModel`。
- 所有模型供应商都从注册中心拿 `ChatClient`。
- `ConcurrentHashMap` 缓存可以避免每次请求重复创建客户端。

### common/ai/StructuredOutputInvoker.java

作用：封装结构化输出。

它处理这些事情：

- 调用 `chatClient.prompt().system().user().call().content()`。
- 使用 `BeanOutputConverter` 转换 JSON。
- 如果模型返回非法 JSON，自动重试。
- 统一追加 Prompt 注入防护说明。

### modules/aiplan/service/LearningPlanGenerateService.java

作用：真正的业务服务。

它不关心底层 HTTP 怎么发，只关心：

1. 读取 prompt 模板。
2. 填充用户目标、计划天数、资料内容。
3. 调用 `StructuredOutputInvoker`。
4. 把 AI 输出保存成学习计划。

## 4. 开发一个 Spring AI 功能的步骤

### 第一步：添加依赖

当前项目在 `app/build.gradle` 中添加：

```gradle
implementation "org.springframework.ai:spring-ai-starter-model-openai:${libs.versions.springAi.get()}"
```

如果功能需要解析文档，再添加 Tika：

```gradle
implementation 'org.apache.tika:tika-core:3.0.0'
implementation 'org.apache.tika:tika-parsers-standard-package:3.0.0'
```

### 第二步：设计配置

不要把 API Key 写死在代码里。用环境变量：

```properties
AI_ENABLED=true
AI_DEFAULT_PROVIDER=openai
OPENAI_BASE_URL=https://api.openai.com
OPENAI_API_KEY=你的_API_KEY
OPENAI_MODEL=gpt-4.1-mini
OPENAI_TEMPERATURE=0.2
```

### 第三步：写配置绑定类

用 `@ConfigurationProperties` 把配置读成 Java 对象：

```java
@Component
@ConfigurationProperties(prefix = "app.ai")
public class LlmProviderProperties {
    private boolean enabled;
    private String defaultProvider;
    private Map<String, ProviderConfig> providers;
}
```

### 第四步：创建 ChatClient

推荐封装到一个注册中心，而不是每个 Service 都自己创建：

```java
ChatClient chatClient = providerRegistry.getDefaultChatClient();
```

### 第五步：设计 Prompt

建议把 Prompt 放到：

```text
app/src/main/resources/prompts
```

本项目有：

```text
learning-plan-system.st
learning-plan-user.st
```

拆成两个文件的好处：

- system prompt 管角色、规则、输出格式。
- user prompt 管本次请求的数据。
- 业务代码更清晰。

### 第六步：设计模型输出 DTO

比如：

```java
public class LearningPlanAiResult {
    private String title;
    private String summary;
    private List<LearningPlanAiTask> tasks;
}
```

注意：AI 输出 DTO 应该简单、字段明确、类型稳定。

### 第七步：用 BeanOutputConverter 生成格式说明

```java
BeanOutputConverter<LearningPlanAiResult> converter =
        new BeanOutputConverter<>(LearningPlanAiResult.class);

String systemPrompt = template.replace("{format}", converter.getFormat());
```

这样模型知道自己应该返回什么结构。

### 第八步：调用模型并转换结果

```java
LearningPlanAiResult result = structuredOutputInvoker.invoke(
        providerRegistry.getDefaultChatClient(),
        systemPrompt,
        userPrompt,
        converter,
        ErrorCode.INTERNAL_ERROR,
        "AI 学习计划生成失败: ",
        "learning-plan",
        log
);
```

### 第九步：加入兜底逻辑

AI 功能一定要考虑失败：

- API Key 没配。
- 网络失败。
- 模型输出格式不正确。
- 模型服务限流。

本项目做法：

```java
if (!providerRegistry.isEnabled()) {
    return fallbackResult(...);
}
```

AI 调用异常时也回退：

```java
catch (Exception e) {
    log.warn("AI 学习计划生成不可用，回退到规则生成: {}", e.getMessage());
    return fallbackResult(...);
}
```

## 5. 怎么测试

### 不启用 AI

保持：

```properties
AI_ENABLED=false
```

然后上传资料，系统会用本地规则生成计划。适合测试前后端、数据库、应用到日程的完整流程。

### 启用 AI

设置：

```properties
AI_ENABLED=true
OPENAI_API_KEY=你的_API_KEY
```

或者：

```properties
AI_ENABLED=true
AI_DEFAULT_PROVIDER=deepseek
DEEPSEEK_API_KEY=你的_API_KEY
```

如果你使用阿里云百炼 DashScope：

```properties
AI_ENABLED=true
AI_DEFAULT_PROVIDER=dashscope
DASHSCOPE_BASE_URL=https://dashscope.aliyuncs.com/compatible-mode/v1
DASHSCOPE_API_KEY=你的百炼_API_KEY
DASHSCOPE_MODEL=qwen-plus
DASHSCOPE_TEMPERATURE=0.2
```

启动后端：

```powershell
.\gradlew.bat :app:bootRun
```

调用接口：

```text
POST http://localhost:8080/api/ai-plans/generate
Content-Type: multipart/form-data
```

表单字段：

- `file`：学习资料文件。
- `goal`：学习目标。
- `startDate`：开始日期，例如 `2026-07-15`。
- `days`：计划天数。
- `dailyMinutes`：每天学习分钟数。
- `difficulty`：难度，例如 `beginner`。

## 6. 读代码顺序

建议按这个顺序读：

1. `application.yml`：先看配置长什么样。
2. `LlmProviderProperties`：看配置如何绑定到 Java。
3. `ApiPathResolver`：看 OpenAI client 如何创建。
4. `LlmProviderRegistry`：看 Spring AI `ChatClient` 如何创建和缓存。
5. `LearningPlanAiResult` / `LearningPlanAiTask`：看 AI 输出结构。
6. `learning-plan-system.st` / `learning-plan-user.st`：看 Prompt 怎么写。
7. `StructuredOutputInvoker`：看如何调用模型并转换 JSON。
8. `LearningPlanGenerateService`：看 AI 能力如何接入业务。
9. `LearningPlanApplyService`：看 AI 结果如何变成真实日程。

## 7. 后续可以怎么扩展

可以继续加这些 AI 功能：

- 日程冲突检测：让 AI 分析一周日程是否过载。
- 每周复盘：根据已完成日程和每日任务生成复盘建议。
- 目标拆解：用户输入长期目标，AI 拆成月计划、周计划、日计划。
- 学习资料问答：上传资料后，基于资料内容回答问题。
- RAG 知识库：把资料切片、向量化、检索后再让 AI 回答。

下一阶段如果要做 RAG，会新增这些能力：

- DocumentReader：读取资料。
- TextSplitter：切分资料。
- EmbeddingModel：生成向量。
- VectorStore：保存和检索向量。
- Advisor/Retriever：把检索结果自动塞进 Prompt。
