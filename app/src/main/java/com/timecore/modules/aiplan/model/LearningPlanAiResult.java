package com.timecore.modules.aiplan.model;

import java.util.List;

/**
 * AI 生成学习计划时要求模型返回的顶层 JSON 结构。
 *
 * <p>这个类不是数据库实体，而是“模型输出 DTO”。
 * BeanOutputConverter 会根据这个类生成格式说明，并把模型返回的 JSON 转成这个对象。</p>
 *
 * <p>期望模型返回类似：
 * {
 *   "title": "14 天 Spring AI 学习计划",
 *   "summary": "每天学习 90 分钟...",
 *   "tasks": [...]
 * }</p>
 */
public class LearningPlanAiResult {
    /**
     * 学习计划标题。
     */
    private String title;

    /**
     * 学习计划摘要，展示给用户预览。
     */
    private String summary;

    /**
     * 每一天的学习任务列表。
     */
    private List<LearningPlanAiTask> tasks;

    /**
     * getter/setter 既给 JSON 转换使用，也给业务代码读取使用。
     */
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public List<LearningPlanAiTask> getTasks() { return tasks; }
    public void setTasks(List<LearningPlanAiTask> tasks) { this.tasks = tasks; }
}
