package com.timecore.common.config;

import java.util.Map;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 大模型 Provider 配置映射类。
 *
 * <p>这个类不直接调用 AI，只负责把 application.yml / 环境变量里的配置读进 Java 对象。
 * LlmProviderRegistry 会使用这些配置去创建 Spring AI 的 ChatClient。</p>
 *
 * <p>对应配置示例：
 * app.ai.enabled=true
 * app.ai.default-provider=openai
 * app.ai.providers.openai.base-url=https://api.openai.com
 * app.ai.providers.openai.api-key=xxx
 * app.ai.providers.openai.model=gpt-4.1-mini</p>
 */
@Component
@ConfigurationProperties(prefix = "app.ai")
public class LlmProviderProperties {

    /**
     * AI 总开关。
     *
     * <p>false 时业务可以不调用模型，走本地规则兜底，方便没有 API Key 的开发环境启动。</p>
     */
    private boolean enabled = false;

    /**
     * 默认使用哪个 provider。
     *
     * <p>例如 openai、deepseek。这个值会作为 providers 这个 Map 的 key。</p>
     */
    private String defaultProvider = "openai";

    /**
     * provider 配置集合。
     *
     * <p>Map 的 key 是 providerId，例如 openai；value 是该 provider 的具体连接参数。</p>
     */
    private Map<String, ProviderConfig> providers;

    /**
     * getter/setter 用于 Spring Boot 配置绑定。
     */
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public String getDefaultProvider() { return defaultProvider; }
    public void setDefaultProvider(String defaultProvider) { this.defaultProvider = defaultProvider; }
    public Map<String, ProviderConfig> getProviders() { return providers; }
    public void setProviders(Map<String, ProviderConfig> providers) { this.providers = providers; }

    /**
     * 单个 provider 的连接配置。
     */
    public static class ProviderConfig {
        /**
         * OpenAI 兼容接口地址，例如 https://api.openai.com 或 https://api.deepseek.com。
         */
        private String baseUrl;

        /**
         * API Key。实际项目不要提交真实 key，只通过环境变量注入。
         */
        private String apiKey;

        /**
         * 模型名称，例如 gpt-4.1-mini、deepseek-chat。
         */
        private String model;

        /**
         * 温度参数。
         *
         * <p>越低输出越稳定，越高越发散。结构化 JSON 场景建议 0.1 到 0.3。</p>
         */
        private Double temperature;

        public String getBaseUrl() { return baseUrl; }
        public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
        public String getApiKey() { return apiKey; }
        public void setApiKey(String apiKey) { this.apiKey = apiKey; }
        public String getModel() { return model; }
        public void setModel(String model) { this.model = model; }
        public Double getTemperature() { return temperature; }
        public void setTemperature(Double temperature) { this.temperature = temperature; }
    }
}
