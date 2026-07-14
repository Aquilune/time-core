package com.timecore.modules.schedule.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
public class CreateScheduleRequest {

    @NotBlank(message = "日程标题不能为空")
    private String title;

    private String description;

    private String location;

    @NotNull(message = "日程分类不能为空")
    private ScheduleCategory category;

    @NotNull(message = "日程优先级不能为空")
    private SchedulePriority priority;

    @NotNull(message = "日程日期不能为空")
    private LocalDate date;

    @NotNull(message = "开始时间不能为空")
    private LocalTime startTime;

    @NotNull(message = "结束时间不能为空")
    private LocalTime endTime;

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

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }
}
