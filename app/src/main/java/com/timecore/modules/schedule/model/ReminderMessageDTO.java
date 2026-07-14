package com.timecore.modules.schedule.model;

import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
public class ReminderMessageDTO {

    private String id;
    private String dailyTaskId;
    private LocalDate reminderDate;
    private String title;
    private String content;
    private Boolean read;
    private LocalDateTime createdAt;

    public void setId(String id) {
        this.id = id;
    }

    public void setDailyTaskId(String dailyTaskId) {
        this.dailyTaskId = dailyTaskId;
    }

    public void setReminderDate(LocalDate reminderDate) {
        this.reminderDate = reminderDate;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public void setRead(Boolean read) {
        this.read = read;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
