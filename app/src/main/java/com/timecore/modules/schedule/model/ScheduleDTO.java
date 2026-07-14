package com.timecore.modules.schedule.model;

import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class ScheduleDTO {

    private String id;
    private String title;
    private String description;
    private String location;
    private ScheduleCategory category;
    private SchedulePriority priority;
    private LocalDateTime start;
    private LocalDateTime end;
    private Boolean completed;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public void setId(String id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public void setCategory(ScheduleCategory category) {
        this.category = category;
    }

    public void setPriority(SchedulePriority priority) {
        this.priority = priority;
    }

    public void setStart(LocalDateTime start) {
        this.start = start;
    }

    public void setEnd(LocalDateTime end) {
        this.end = end;
    }

    public void setCompleted(Boolean completed) {
        this.completed = completed;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
