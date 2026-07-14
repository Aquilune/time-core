package com.timecore.modules.schedule.model;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;

@Getter
public class CreateDailyTaskRequest {

    @NotBlank(message = "Task title is required")
    private String title;

    private String description;

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
