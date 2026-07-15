package com.timecore.common.ai;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 结构化输出配置。
 *
 * <p>@ConfigurationProperties(prefix = "app.ai") 表示：
 * Spring Boot 启动时，会把 application.yml 中 app.ai 下的同名配置绑定到这个类。</p>
 *
 * <p>例如：
 * app.ai.structured-max-attempts -> structuredMaxAttempts。</p>
 */
@Component
@ConfigurationProperties(prefix = "app.ai")
public class StructuredOutputProperties {

    /**
     * 结构化输出最多尝试次数。
     *
     * <p>模型偶尔会返回 Markdown 代码块或解释文字，第一次解析失败后可以重试。</p>
     */
    private int structuredMaxAttempts = 2;

    /**
     * 重试 prompt 里是否带上上次失败原因。
     *
     * <p>带上失败原因可以帮助模型修正输出；但不能带太长，所以还有长度限制。</p>
     */
    private boolean structuredIncludeLastError = true;

    /**
     * 上次失败原因写入 retry prompt 的最大长度。
     */
    private int structuredErrorMessageMaxLength = 200;

    /**
     * JavaBean getter/setter 是 @ConfigurationProperties 默认绑定方式之一。
     */
    public int getStructuredMaxAttempts() { return structuredMaxAttempts; }
    public void setStructuredMaxAttempts(int structuredMaxAttempts) { this.structuredMaxAttempts = structuredMaxAttempts; }
    public boolean isStructuredIncludeLastError() { return structuredIncludeLastError; }
    public void setStructuredIncludeLastError(boolean structuredIncludeLastError) { this.structuredIncludeLastError = structuredIncludeLastError; }
    public int getStructuredErrorMessageMaxLength() { return structuredErrorMessageMaxLength; }
    public void setStructuredErrorMessageMaxLength(int structuredErrorMessageMaxLength) { this.structuredErrorMessageMaxLength = structuredErrorMessageMaxLength; }
}
