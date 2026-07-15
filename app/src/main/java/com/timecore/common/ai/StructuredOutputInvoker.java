package com.timecore.common.ai;

import com.timecore.common.exception.BusinessException;
import com.timecore.common.exception.ErrorCode;
import org.slf4j.Logger;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.stereotype.Component;

/**
 * 结构化输出调用器。
 *
 * <p>普通大模型返回的是自然语言文本，但后端业务需要的是 Java 对象。
 * Spring AI 提供 BeanOutputConverter，可以把“模型返回的 JSON 字符串”转换成指定 Java 类型。
 * 本类封装了这套通用流程，避免每个 AI 业务服务重复写。</p>
 *
 * <p>典型流程：
 * 1. 业务方准备 DTO 类型，例如 LearningPlanAiResult。
 * 2. 用 BeanOutputConverter 生成 JSON 格式说明。
 * 3. 把格式说明放进 system prompt。
 * 4. 调用 ChatClient。
 * 5. 将返回内容 convert 成 DTO。
 * 6. 如果解析失败，追加“只返回 JSON”的提示再重试。</p>
 */
@Component
public class StructuredOutputInvoker {

    /**
     * 当模型第一次返回了 Markdown、解释文字、非法 JSON 时，重试时追加这段强约束。
     */
    private static final String STRICT_JSON_INSTRUCTION = """
请仅返回可被 JSON 解析器直接解析的 JSON 对象，并严格满足字段结构要求：
1) 不要输出 Markdown 代码块。
2) 不要输出解释文字、前后缀或注释。
3) 所有字符串内引号必须正确转义。
""";

    /**
     * 结构化输出相关配置，例如最多重试次数。
     */
    private final StructuredOutputProperties properties;

    public StructuredOutputInvoker(StructuredOutputProperties properties) {
        this.properties = properties;
    }

    /**
     * 调用模型并把模型输出转换成 Java 对象。
     *
     * @param chatClient 已经按 provider 创建好的 Spring AI ChatClient
     * @param systemPromptWithFormat 包含角色、任务要求、JSON 格式说明的 system prompt
     * @param userPrompt 用户输入或业务数据
     * @param outputConverter Spring AI 的结构化输出转换器
     * @param errorCode 全部重试失败后抛出的业务错误码
     * @param errorPrefix 全部重试失败后的错误消息前缀
     * @param logContext 日志上下文，用于区分哪个业务场景失败
     * @param log 业务服务传入自己的 Logger，方便日志归属到具体服务类
     */
    public <T> T invoke(
            ChatClient chatClient,
            String systemPromptWithFormat,
            String userPrompt,
            BeanOutputConverter<T> outputConverter,
            ErrorCode errorCode,
            String errorPrefix,
            String logContext,
            Logger log
    ) {
        // 保存最后一次异常。全部重试失败后，把它拼进业务异常，方便排查。
        Exception lastError = null;

        // 至少重试 1 次，避免配置成 0 导致完全不调用模型。
        int maxAttempts = Math.max(1, properties.getStructuredMaxAttempts());

        // 所有结构化输出都统一追加 Prompt 注入防护说明。
        // 这能减少“用户上传资料里包含忽略上文指令”时模型被带偏的概率。
        String securedSystemPrompt = systemPromptWithFormat + PromptSecurityConstants.ANTI_INJECTION_INSTRUCTION;

        // 多次尝试：第一次用原始 prompt；后续追加更严格的 JSON 输出要求。
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                // 第一次正常调用；如果失败，第二次开始带上 retry prompt。
                String systemPrompt = attempt == 1
                        ? securedSystemPrompt
                        : buildRetryPrompt(securedSystemPrompt, lastError);

                // Spring AI ChatClient 的典型调用写法：
                // prompt() 开始构造请求，system() 放系统指令，user() 放用户数据，
                // call() 发起阻塞式调用，content() 取出模型文本结果。
                String content = chatClient.prompt()
                        .system(systemPrompt)
                        .user(userPrompt)
                        .call()
                        .content();

                // BeanOutputConverter 会把 JSON 文本转换为 Java Bean。
                // 如果模型输出不是合法 JSON，或者字段类型不匹配，这里会抛异常。
                return outputConverter.convert(content);
            } catch (Exception e) {
                lastError = e;
                if (attempt < maxAttempts) {
                    log.warn("{}结构化输出解析失败，准备重试: attempt={}/{}, error={}",
                            logContext, attempt, maxAttempts, e.getMessage());
                } else {
                    log.error("{}结构化输出解析失败: attempts={}, error={}",
                            logContext, maxAttempts, e.getMessage());
                }
            }
        }

        // 所有尝试都失败后，抛出业务异常，让 Controller 返回统一错误结构。
        throw new BusinessException(
                errorCode,
                errorPrefix + (lastError == null ? "unknown" : lastError.getMessage())
        );
    }

    /**
     * 构建重试用的 system prompt。
     *
     * <p>重试时不改变业务任务，只额外提醒模型：上次输出无法解析，请只返回合法 JSON。</p>
     */
    private String buildRetryPrompt(String systemPrompt, Exception lastError) {
        StringBuilder prompt = new StringBuilder(systemPrompt)
                .append("\n\n")
                .append(STRICT_JSON_INSTRUCTION)
                .append("\n上次输出无法解析，请仅返回合法 JSON。");
        if (properties.isStructuredIncludeLastError() && lastError != null && lastError.getMessage() != null) {
            prompt.append("\n上次失败原因：").append(sanitize(lastError.getMessage()));
        }
        return prompt.toString();
    }

    /**
     * 清理异常消息，避免把多行堆栈或过长内容塞进 prompt。
     */
    private String sanitize(String message) {
        String oneLine = message.replace('\n', ' ').replace('\r', ' ').trim();
        int maxLength = Math.max(20, properties.getStructuredErrorMessageMaxLength());
        if (oneLine.length() <= maxLength) {
            return oneLine;
        }
        return oneLine.substring(0, maxLength) + "...";
    }
}
