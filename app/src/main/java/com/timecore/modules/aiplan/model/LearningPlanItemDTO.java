package com.timecore.modules.aiplan.model;

import com.timecore.modules.schedule.model.ScheduleCategory;
import com.timecore.modules.schedule.model.SchedulePriority;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
public class LearningPlanItemDTO {
    private String id;
    private Integer dayIndex;
    private LocalDate planDate;
    private String title;
    private String description;
    private LocalTime startTime;
    private LocalTime endTime;
    private ScheduleCategory category;
    private SchedulePriority priority;
    private Boolean dailyTask;
    private Boolean applied;
    private String scheduleId;

    public void setId(String id) { this.id = id; }

    public void setDayIndex(Integer dayIndex) { this.dayIndex = dayIndex; }

    public void setPlanDate(LocalDate planDate) { this.planDate = planDate; }

    public void setTitle(String title) { this.title = title; }

    public void setDescription(String description) { this.description = description; }

    public void setStartTime(LocalTime startTime) { this.startTime = startTime; }

    public void setEndTime(LocalTime endTime) { this.endTime = endTime; }

    public void setCategory(ScheduleCategory category) { this.category = category; }

    public void setPriority(SchedulePriority priority) { this.priority = priority; }

    public void setDailyTask(Boolean dailyTask) { this.dailyTask = dailyTask; }

    public void setApplied(Boolean applied) { this.applied = applied; }

    public void setScheduleId(String scheduleId) { this.scheduleId = scheduleId; }
}
