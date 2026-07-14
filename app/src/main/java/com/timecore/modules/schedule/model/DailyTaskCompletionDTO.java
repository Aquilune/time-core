package com.timecore.modules.schedule.model;

import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
public class DailyTaskCompletionDTO {

    private String taskId;
    private LocalDate taskDate;
    private Boolean completed;
    private Boolean protectedCompletion;
    private LocalDateTime completedAt;

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public void setTaskDate(LocalDate taskDate) {
        this.taskDate = taskDate;
    }

    public void setCompleted(Boolean completed) {
        this.completed = completed;
    }

    public void setProtectedCompletion(Boolean protectedCompletion) {
        this.protectedCompletion = protectedCompletion;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }
}
