package com.timecore.modules.schedule;

import com.timecore.common.result.Result;
import com.timecore.modules.schedule.model.CreateScheduleRequest;
import com.timecore.modules.schedule.model.ScheduleCategory;
import com.timecore.modules.schedule.model.ScheduleDTO;
import com.timecore.modules.schedule.model.SchedulePriority;
import com.timecore.modules.schedule.model.UpdateScheduleRequest;
import com.timecore.modules.schedule.service.ScheduleService;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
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
@RequestMapping("/api/schedules")
public class ScheduleController {

    private static final Logger log = LoggerFactory.getLogger(ScheduleController.class);

    private final ScheduleService scheduleService;

    public ScheduleController(ScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }

    @PostMapping
    public Result<ScheduleDTO> create(@Valid @RequestBody CreateScheduleRequest request) {
        log.info("Create schedule: {}", request.getTitle());
        return Result.success(scheduleService.create(request));
    }

    @GetMapping("/{id}")
    public Result<ScheduleDTO> getById(@PathVariable Long id) {
        return Result.success(scheduleService.getById(id));
    }

    @GetMapping
    public Result<List<ScheduleDTO>> getAll(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) Boolean completed,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end
    ) {
        ScheduleCategory scheduleCategory = category == null ? null : ScheduleCategory.fromValue(category);
        SchedulePriority schedulePriority = priority == null ? null : SchedulePriority.fromValue(priority);
        return Result.success(scheduleService.getAll(scheduleCategory, schedulePriority, completed, start, end));
    }

    @PutMapping("/{id}")
    public Result<ScheduleDTO> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateScheduleRequest request
    ) {
        log.info("Update schedule: id={}", id);
        return Result.success(scheduleService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        log.info("Delete schedule: id={}", id);
        scheduleService.delete(id);
        return Result.success();
    }

    @PatchMapping("/{id}/completed")
    public Result<ScheduleDTO> updateCompleted(
            @PathVariable Long id,
            @RequestParam Boolean completed
    ) {
        return Result.success(scheduleService.updateCompleted(id, completed));
    }

    @PatchMapping("/{id}/toggle-completed")
    public Result<ScheduleDTO> toggleCompleted(@PathVariable Long id) {
        return Result.success(scheduleService.toggleCompleted(id));
    }
}
