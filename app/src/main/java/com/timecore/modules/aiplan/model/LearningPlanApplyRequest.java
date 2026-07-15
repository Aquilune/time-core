package com.timecore.modules.aiplan.model;

import lombok.Getter;

@Getter
public class LearningPlanApplyRequest {
    private Boolean applySchedules = true;
    private Boolean applyDailyTasks = false;

    public void setApplySchedules(Boolean applySchedules) { this.applySchedules = applySchedules; }

    public void setApplyDailyTasks(Boolean applyDailyTasks) { this.applyDailyTasks = applyDailyTasks; }
}
