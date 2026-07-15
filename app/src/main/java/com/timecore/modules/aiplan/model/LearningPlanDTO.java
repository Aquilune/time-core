package com.timecore.modules.aiplan.model;

import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
public class LearningPlanDTO {
    private String id;
    private String title;
    private String summary;
    private String sourceFilename;
    private String goal;
    private LocalDate startDate;
    private Integer days;
    private Integer dailyMinutes;
    private String difficulty;
    private String status;
    private String dailyTaskId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<LearningPlanItemDTO> items;

    public void setId(String id) { this.id = id; }

    public void setTitle(String title) { this.title = title; }

    public void setSummary(String summary) { this.summary = summary; }

    public void setSourceFilename(String sourceFilename) { this.sourceFilename = sourceFilename; }

    public void setGoal(String goal) { this.goal = goal; }

    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public void setDays(Integer days) { this.days = days; }

    public void setDailyMinutes(Integer dailyMinutes) { this.dailyMinutes = dailyMinutes; }

    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public void setStatus(String status) { this.status = status; }

    public void setDailyTaskId(String dailyTaskId) { this.dailyTaskId = dailyTaskId; }

    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public void setItems(List<LearningPlanItemDTO> items) { this.items = items; }
}
