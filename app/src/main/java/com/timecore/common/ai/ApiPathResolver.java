package com.timecore.common.ai;

import com.openai.client.OpenAIClient;
import com.openai.client.OpenAIClientImpl;
import com.openai.core.ClientOptions;
import com.openai.core.Timeout;
import com.openai.credential.BearerTokenCredential;
import java.time.Duration;
import java.util.regex.Pattern;
import org.springframework.ai.openai.http.okhttp.SpringAiOpenAiHttpClient;

/**
 * OpenAI 兼容接口地址和底层 Client 构建工具。
 *
 * <p>Spring AI 的 OpenAiChatModel 底层依赖 OpenAI Java SDK 发起 HTTP 请求。
 * 本类负责把用户配置的 baseUrl/apiKey 转成 OpenAIClient，供 LlmProviderRegistry 创建 ChatModel。</p>
 *
 * <p>为什么单独抽这个类：
 * 1. OpenAI 官方地址、DeepSeek、LM Studio、Ollama 兼容网关等通常都走 OpenAI-compatible API。
 * 2. 有的配置写到 https://api.openai.com，有的写到 https://api.openai.com/v1。
 * 3. 统一在这里补齐 /v1，可以避免每个业务模块重复处理。</p>
 */
public final class ApiPathResolver {

    /**
     * 连接超时：建立 TCP/HTTPS 连接最多等待 10 秒。
     */
    private static final int DEFAULT_CONNECT_TIMEOUT = 10_000;

    /**
     * 读取超时：大模型生成较慢，所以读取响应最多等待 300 秒。
     */
    private static final int DEFAULT_READ_TIMEOUT = 300_000;

    /**
     * 判断 baseUrl 是否已经以 /v1、/v1beta 等版本号结尾。
     */
    private static final Pattern TRAILING_VERSION = Pattern.compile("/v\\d+[a-zA-Z0-9]*$");

    /**
     * 工具类不需要被实例化，所以构造器私有化。
     */
    private ApiPathResolver() {}

    /**
     * 使用默认超时时间创建 OpenAI Java SDK 的同步客户端。
     *
     * @param baseUrl 模型服务地址，比如 https://api.openai.com 或 https://api.deepseek.com
     * @param apiKey 模型服务 API Key
     * @return 可以被 Spring AI OpenAiChatModel 复用的 OpenAIClient
     */
    public static OpenAIClient buildOpenAiClient(String baseUrl, String apiKey) {
        return buildOpenAiClient(baseUrl, apiKey, DEFAULT_CONNECT_TIMEOUT, DEFAULT_READ_TIMEOUT);
    }

    /**
     * 创建 OpenAIClient 的完整版本，允许调用方自定义超时。
     *
     * <p>Spring AI 2.x 的 OpenAiChatModel 支持直接传入 OpenAIClient。
     * 这也是 interview-guide 中采用的方式：自己构建底层 client，再交给 Spring AI。</p>
     */
    public static OpenAIClient buildOpenAiClient(
            String baseUrl,
            String apiKey,
            int connectTimeout,
            int readTimeout
    ) {
        // OpenAI Java SDK 使用 Timeout 对象统一描述连接、读取等超时。
        Timeout timeout = Timeout.builder()
                .connect(Duration.ofMillis(connectTimeout))
                .read(Duration.ofMillis(readTimeout))
                .build();

        // ClientOptions 是 OpenAI Java SDK 的核心配置对象。
        // apiKey/credential 用于鉴权，baseUrl 用于支持 OpenAI 兼容服务。
        // SpringAiOpenAiHttpClient 是 Spring AI 提供的 OkHttp 适配器。
        ClientOptions options = ClientOptions.Companion.builder()
                .apiKey(apiKey)
                .credential(BearerTokenCredential.create(apiKey))
                .baseUrl(resolveVersionedBaseUrl(baseUrl))
                .timeout(timeout)
                .httpClient(SpringAiOpenAiHttpClient.builder().timeout(timeout).build())
                .build();

        // OpenAIClientImpl 是同步客户端；异步客户端可以通过 openAiClient.async() 得到。
        return new OpenAIClientImpl(options);
    }

    /**
     * 把 baseUrl 统一修正为带版本号的地址。
     *
     * <p>示例：
     * - https://api.openai.com -> https://api.openai.com/v1
     * - https://api.openai.com/v1 -> 保持不变</p>
     */
    public static String resolveVersionedBaseUrl(String baseUrl) {
        String stripped = stripTrailingSlashes(baseUrl);
        if (baseUrlContainsVersion(stripped)) {
            return stripped;
        }
        return stripped + "/v1";
    }

    /**
     * 判断地址末尾是否已经包含版本号。
     */
    public static boolean baseUrlContainsVersion(String baseUrl) {
        if (baseUrl == null || baseUrl.isBlank()) {
            return false;
        }
        return TRAILING_VERSION.matcher(stripTrailingSlashes(baseUrl)).find();
    }

    /**
     * 去掉地址末尾多余的斜杠，避免拼出 https://api.openai.com//v1 这样的地址。
     */
    public static String stripTrailingSlashes(String value) {
        if (value == null) {
            return "";
        }
        String result = value.trim();
        while (result.endsWith("/")) {
            result = result.substring(0, result.length() - 1);
        }
        return result;
    }
}
