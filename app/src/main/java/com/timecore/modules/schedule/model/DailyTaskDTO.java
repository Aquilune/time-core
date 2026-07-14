package com.timecore.modules.schedule.model;

import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
public class DailyTaskDTO {

    private String id;                          // id
    private String title;                       // 标题
    private String description;                 // 描述
    private Boolean enabled;                    // 是否停用
    private LocalDate taskDate;                 // 任务日期
    private Boolean completedToday;             // 今日是否已完成
    private Integer streakDays;                 // 连续天数
    private Integer protectionCardCount;        // 保护卡数量
    private LocalDateTime completedAt;          // 完成时间
    private LocalDateTime createdAt;            // 创建时间
    private LocalDateTime updatedAt;            // 更新时间

    public void setId(String id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    public void setTaskDate(LocalDate taskDate) {
        this.taskDate = taskDate;
    }

    public void setCompletedToday(Boolean completedToday) {
        this.completedToday = completedToday;
    }

    public void setStreakDays(Integer streakDays) {
        this.streakDays = streakDays;
    }

    public void setProtectionCardCount(Integer protectionCardCount) {
        this.protectionCardCount = protectionCardCount;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
