package com.timecore.common.ai;

import com.timecore.common.config.LlmProviderProperties;
import com.timecore.common.config.LlmProviderProperties.ProviderConfig;
import com.timecore.common.exception.BusinessException;
import com.timecore.common.exception.ErrorCode;
import com.openai.client.OpenAIClient;
import io.micrometer.observation.ObservationRegistry;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.stereotype.Component;

/**
 * 大模型 Provider 注册中心。
 *
 * <p>在业务代码里，我们不希望到处写“怎么创建 OpenAiChatModel、怎么设置 apiKey、怎么设置 model”。
 * 因此统一把 provider 配置读取、ChatClient 创建、缓存放到这个类里。</p>
 *
 * <p>Spring AI 中几个核心概念：
 * 1. ChatModel：真正表示一个聊天模型，例如 OpenAiChatModel。
 * 2. ChatClient：Spring AI 提供的更好用的调用门面，支持 prompt().system().user().call() 链式写法。
 * 3. ChatOptions：模型参数，例如 model、temperature。
 * 4. Provider：本项目里的概念，表示一组 baseUrl/apiKey/model 配置。</p>
 */
@Component
public class LlmProviderRegistry {

    private static final Logger log = LoggerFactory.getLogger(LlmProviderRegistry.class);

    /**
     * 绑定 application.yml 里的 app.ai 配置。
     *
     * <p>例如 app.ai.providers.openai.api-key 会进入 properties.providers["openai"].apiKey。</p>
     */
    private final LlmProviderProperties properties;

    /**
     * Micrometer 观测对象。
     *
     * <p>Spring AI 的 ChatModel 可以接入 ObservationRegistry，方便未来做日志、指标、链路追踪。
     * 当前项目没有深入配置监控，但传进去可以保持 Spring AI 的标准扩展能力。</p>
     */
    private final ObservationRegistry observationRegistry;

    /**
     * ChatClient 缓存。
     *
     * <p>创建 ChatClient 要构造 HTTP client、模型参数等对象，没有必要每次请求都创建。
     * ConcurrentHashMap 保证在多线程 Web 请求下也能安全缓存。</p>
     */
    private final Map<String, ChatClient> clientCache = new ConcurrentHashMap<>();

    /**
     * Spring 会自动注入配置类和 ObservationRegistry。
     */
    public LlmProviderRegistry(LlmProviderProperties properties, ObservationRegistry observationRegistry) {
        this.properties = properties;
        this.observationRegistry = observationRegistry;
    }

    /**
     * 判断 AI 总开关是否开启。
     *
     * <p>业务服务可以用它决定：调用真实模型，还是走本地兜底逻辑。</p>
     */
    public boolean isEnabled() {
        return properties.isEnabled();
    }

    /**
     * 获取默认 provider 对应的 ChatClient。
     *
     * <p>默认 provider 来自 app.ai.default-provider，没配时用 openai。</p>
     */
    public ChatClient getDefaultChatClient() {
        return getChatClient(resolveDefaultProviderId());
    }

    /**
     * 根据传入 providerId 获取 ChatClient；如果 providerId 为空，就回退到默认 provider。
     */
    public ChatClient getChatClientOrDefault(String providerId) {
        if (providerId == null || providerId.isBlank()) {
            return getDefaultChatClient();
        }
        return getChatClient(providerId);
    }

    /**
     * 获取指定 provider 的 ChatClient。
     *
     * <p>computeIfAbsent 的意思是：缓存里有就直接返回，没有就调用 createChatClient 创建并放入缓存。</p>
     */
    public ChatClient getChatClient(String providerId) {
        if (!properties.isEnabled()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "AI 功能未启用，请配置 AI_ENABLED=true");
        }
        return clientCache.computeIfAbsent(providerId, this::createChatClient);
    }

    /**
     * 清空缓存。
     *
     * <p>如果未来做“后台动态修改 API Key / 模型名”，保存配置后调用 reload，
     * 下一次请求就会重新按新配置创建 ChatClient。</p>
     */
    public void reload() {
        int size = clientCache.size();
        clientCache.clear();
        log.info("AI Provider cache cleared: {} entries", size);
    }

    /**
     * 根据 provider 配置创建 Spring AI 的 ChatClient。
     *
     * <p>调用链是：
     * application.yml -> LlmProviderProperties -> OpenAIClient -> OpenAiChatModel -> ChatClient。</p>
     */
    private ChatClient createChatClient(String providerId) {
        // 1. 从配置里取出 provider，例如 openai/deepseek。
        ProviderConfig config = loadProviderOrThrow(providerId);

        // 2. 构建 OpenAI Java SDK 客户端。
        // Spring AI 的 OpenAiChatModel 底层会使用它发送 HTTP 请求。
        OpenAIClient openAiClient = ApiPathResolver.buildOpenAiClient(config.getBaseUrl(), config.getApiKey());

        // 3. 构建模型参数。
        // model 表示具体模型名；temperature 越低，输出越稳定，越适合结构化 JSON。
        OpenAiChatOptions options = OpenAiChatOptions.builder()
                .model(config.getModel())
                .temperature(config.getTemperature() == null ? 0.2 : config.getTemperature())
                .build();

        // 4. 构建 ChatModel。
        // OpenAiChatModel 是 Spring AI 对 OpenAI-compatible 聊天模型的封装。
        OpenAiChatModel chatModel = OpenAiChatModel.builder()
                .openAiClient(openAiClient)
                .openAiClientAsync(openAiClient.async())
                .options(options)
                .observationRegistry(observationRegistry == null ? ObservationRegistry.NOOP : observationRegistry)
                .build();

        // 5. 用 ChatModel 构建 ChatClient。
        // 业务层通常只和 ChatClient 打交道，因为它的 prompt API 更直观。
        return ChatClient.builder(chatModel).build();
    }

    /**
     * 读取并校验 provider 配置。
     */
    private ProviderConfig loadProviderOrThrow(String providerId) {
        Map<String, ProviderConfig> providers = properties.getProviders();
        ProviderConfig config = providers == null ? null : providers.get(providerId);
        if (config == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "未知 AI Provider: " + providerId);
        }
        if (isBlank(config.getBaseUrl()) || isBlank(config.getApiKey()) || isBlank(config.getModel())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "AI Provider 配置不完整: " + providerId);
        }
        return config;
    }

    /**
     * 解析默认 providerId。
     */
    private String resolveDefaultProviderId() {
        return isBlank(properties.getDefaultProvider()) ? "openai" : properties.getDefaultProvider();
    }

    /**
     * 小工具方法：判断字符串是否为空。
     */
    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
