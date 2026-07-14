package com.timecore.modules.schedule;

import com.timecore.common.result.Result;
import com.timecore.modules.schedule.model.CreateDailyTaskRequest;
import com.timecore.modules.schedule.model.DailyTaskCompletionDTO;
import com.timecore.modules.schedule.model.DailyTaskDTO;
import com.timecore.modules.schedule.model.ReminderMessageDTO;
import com.timecore.modules.schedule.model.UpdateDailyTaskRequest;
import com.timecore.modules.schedule.service.DailyTaskService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/daily-tasks")
public class DailyTaskController {

    private static final Logger log = LoggerFactory.getLogger(DailyTaskController.class);

    private final DailyTaskService dailyTaskService;

    public DailyTaskController(DailyTaskService dailyTaskService) {
        this.dailyTaskService = dailyTaskService;
    }

    @PostMapping
    public Result<DailyTaskDTO> create(@Valid @RequestBody CreateDailyTaskRequest request) {
        log.info("Create daily task: {}", request.getTitle());
        return Result.success(dailyTaskService.create(request));
    }

    @GetMapping
    public Result<List<DailyTaskDTO>> getAll(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return Result.success(dailyTaskService.getAll(date));
    }

    @PutMapping("/{id}")
    public Result<DailyTaskDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateDailyTaskRequest request
    ) {
        return Result.success(dailyTaskService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        dailyTaskService.delete(id);
        return Result.success();
    }

    @PatchMapping("/{id}/completed")
    public Result<DailyTaskDTO> updateCompletion(
            @PathVariable Long id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam Boolean completed
    ) {
        return Result.success(dailyTaskService.updateCompletion(id, date, completed));
    }

    @PatchMapping("/{id}/toggle-completed")
    public Result<DailyTaskDTO> toggleCompletion(
            @PathVariable Long id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return Result.success(dailyTaskService.toggleCompletion(id, date));
    }

    @PatchMapping("/{id}/protection-card")
    public Result<DailyTaskDTO> useProtectionCard(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return Result.success(dailyTaskService.useProtectionCard(id, date));
    }

    @GetMapping("/{id}/completions")
    public Result<List<DailyTaskCompletionDTO>> getCompletionCalendar(
            @PathVariable Long id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end
    ) {
        log.info("getCompletionCalendar id={}, start={}, end={}", id, start, end);
        return Result.success(dailyTaskService.getCompletionCalendar(id, start, end));
    }

    @PostMapping("/reminders/scan")
    public Result<List<ReminderMessageDTO>> scanReminders() {
        return Result.success(dailyTaskService.scanAndCreateTodayReminders());
    }

    @GetMapping("/reminders")
    public Result<List<ReminderMessageDTO>> getReminders(
            @RequestParam(required = false, defaultValue = "false") Boolean unreadOnly
    ) {
        return Result.success(dailyTaskService.getReminderMessages(unreadOnly));
    }

    @PatchMapping("/reminders/{id}/read")
    public Result<ReminderMessageDTO> markReminderRead(@PathVariable Long id) {
        return Result.success(dailyTaskService.markReminderRead(id));
    }

    @PatchMapping("/reminders/read-all")
    public Result<Void> markAllReminderRead() {
        dailyTaskService.markAllReminderRead();
        return Result.success();
    }
}
