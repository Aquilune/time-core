package com.timecore.modules.aiplan.model;

import java.time.LocalDate;
import java.util.List;
import lombok.Getter;

@Getter
public class LearningPlanUpdateRequest {
    private String title;
    private String summary;
    private String goal;
    private LocalDate startDate;
    private Integer days;
    private Integer dailyMinutes;
    private String difficulty;
    private List<LearningPlanItemUpdateRequest> items;

    public void setTitle(String title) { this.title = title; }
    public void setSummary(String summary) { this.summary = summary; }
    public void setGoal(String goal) { this.goal = goal; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public void setDays(Integer days) { this.days = days; }
    public void setDailyMinutes(Integer dailyMinutes) { this.dailyMinutes = dailyMinutes; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }
    public void setItems(List<LearningPlanItemUpdateRequest> items) { this.items = items; }
}
