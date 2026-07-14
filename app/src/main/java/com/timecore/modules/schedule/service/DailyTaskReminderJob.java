package com.timecore.modules.schedule.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class DailyTaskReminderJob {

    private static final Logger log = LoggerFactory.getLogger(DailyTaskReminderJob.class);

    private final DailyTaskService dailyTaskService;

    public DailyTaskReminderJob(DailyTaskService dailyTaskService) {
        this.dailyTaskService = dailyTaskService;
    }

    @Scheduled(cron = "${time-core.daily-task.reminder-cron:0 0 7 * * *}", zone = "${time-core.daily-task.reminder-zone:Asia/Shanghai}")
    public void createDailyTaskReminders() {
        int count = dailyTaskService.scanAndCreateTodayReminders().size();
        log.info("Daily task reminder scan finished, messageCount={}", count);
    }
}
