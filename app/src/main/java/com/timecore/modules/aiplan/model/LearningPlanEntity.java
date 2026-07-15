package com.timecore.modules.aiplan.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Entity
@Table(name = "learning_plan")
public class LearningPlanEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 160)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String summary;

    @Column(name = "source_filename", length = 255)
    private String sourceFilename;

    @Column(columnDefinition = "TEXT")
    private String goal;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private Integer days;

    @Column(name = "daily_minutes", nullable = false)
    private Integer dailyMinutes;

    @Column(length = 40)
    private String difficulty;

    @Column(nullable = false, length = 40)
    private String status;

    @Column(name = "daily_task_id")
    private Long dailyTaskId;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public void setId(Long id) { this.id = id; }

    public void setTitle(String title) { this.title = title; }

    public void setSummary(String summary) { this.summary = summary; }

    public void setSourceFilename(String sourceFilename) { this.sourceFilename = sourceFilename; }

    public void setGoal(String goal) { this.goal = goal; }

    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public void setDays(Integer days) { this.days = days; }

    public void setDailyMinutes(Integer dailyMinutes) { this.dailyMinutes = dailyMinutes; }

    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public void setStatus(String status) { this.status = status; }

    public void setDailyTaskId(Long dailyTaskId) { this.dailyTaskId = dailyTaskId; }
}
