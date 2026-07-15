package com.timecore.modules.aiplan.model;

/**
 * AI 为某一天生成的学习任务。
 *
 * <p>这个类同样是“模型输出 DTO”，字段应该尽量简单明确。
 * 字段越复杂，模型越容易输出错误 JSON；字段越贴近业务，后续转日程越容易。</p>
 */
public class LearningPlanAiTask {
    /**
     * 第几天，从 1 开始。
     */
    private Integer dayIndex;

    /**
     * 任务标题，后续会变成日程标题。
     */
    private String title;

    /**
     * 任务说明，后续会变成日程描述。
     */
    private String description;

    /**
     * 优先级，只允许 low、medium、high。
     *
     * <p>服务层会把它转换成 SchedulePriority 枚举。</p>
     */
    private String priority;

    /**
     * 是否建议同步成每日任务。
     */
    private Boolean dailyTask;

    public Integer getDayIndex() { return dayIndex; }
    public void setDayIndex(Integer dayIndex) { this.dayIndex = dayIndex; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }
    public Boolean getDailyTask() { return dailyTask; }
    public void setDailyTask(Boolean dailyTask) { this.dailyTask = dailyTask; }
}
