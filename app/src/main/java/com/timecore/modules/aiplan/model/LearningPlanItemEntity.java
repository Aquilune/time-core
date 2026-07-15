package com.timecore.modules.aiplan.model;

import com.timecore.modules.schedule.model.ScheduleCategory;
import com.timecore.modules.schedule.model.SchedulePriority;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Entity
@Table(name = "learning_plan_item")
public class LearningPlanItemEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id", nullable = false)
    private LearningPlanEntity plan;

    @Column(name = "day_index", nullable = false)
    private Integer dayIndex;

    @Column(name = "plan_date", nullable = false)
    private LocalDate planDate;

    @Column(nullable = false, length = 160)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private ScheduleCategory category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private SchedulePriority priority;

    @Column(name = "daily_task", nullable = false)
    private Boolean dailyTask;

    @Column(nullable = false)
    private Boolean applied = false;

    @Column(name = "schedule_id")
    private Long scheduleId;

    public void setId(Long id) { this.id = id; }

    public void setPlan(LearningPlanEntity plan) { this.plan = plan; }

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

    public void setScheduleId(Long scheduleId) { this.scheduleId = scheduleId; }
}
