package com.timecore.modules.schedule.service;

import com.timecore.common.exception.BusinessException;
import com.timecore.common.exception.ErrorCode;
import com.timecore.modules.schedule.model.CreateDailyTaskRequest;
import com.timecore.modules.schedule.model.DailyTaskCompletionDTO;
import com.timecore.modules.schedule.model.DailyTaskCompletionEntity;
import com.timecore.modules.schedule.model.DailyTaskDTO;
import com.timecore.modules.schedule.model.DailyTaskEntity;
import com.timecore.modules.schedule.model.ReminderMessageDTO;
import com.timecore.modules.schedule.model.ReminderMessageEntity;
import com.timecore.modules.schedule.model.UpdateDailyTaskRequest;
import com.timecore.modules.schedule.repository.DailyTaskCompletionRepository;
import com.timecore.modules.schedule.repository.DailyTaskRepository;
import com.timecore.modules.schedule.repository.ReminderMessageRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DailyTaskService {

    private final DailyTaskRepository taskRepository;
    private final DailyTaskCompletionRepository completionRepository;
    private final ReminderMessageRepository reminderRepository;

    public DailyTaskService(
            DailyTaskRepository taskRepository,
            DailyTaskCompletionRepository completionRepository,
            ReminderMessageRepository reminderRepository
    ) {
        this.taskRepository = taskRepository;
        this.completionRepository = completionRepository;
        this.reminderRepository = reminderRepository;
    }

    // 创建每日任务：初始化任务基础信息，同时把保护卡数量和已发卡周数置为 0。
    @Transactional
    public DailyTaskDTO create(CreateDailyTaskRequest request) {
        DailyTaskEntity entity = new DailyTaskEntity();
        entity.setTitle(request.getTitle());
        entity.setDescription(request.getDescription());
        entity.setEnabled(true);
        entity.setProtectionCardCount(0);
        entity.setAwardedProtectionWeeks(0);
        return toDTO(taskRepository.save(entity), null, LocalDate.now());
    }

    // 更新每日任务：只修改标题、描述和启用状态；当天打卡状态会从 completion 表重新查询。
    @Transactional
    public DailyTaskDTO update(Long id, UpdateDailyTaskRequest request) {
        DailyTaskEntity entity = getTaskByIdOrThrow(id);
        entity.setTitle(request.getTitle());
        entity.setDescription(request.getDescription());
        entity.setEnabled(request.getEnabled());
        return toDTO(taskRepository.save(entity), findCompletion(entity, LocalDate.now()).orElse(null), LocalDate.now());
    }

    // 删除每日任务：先删除关联提醒和打卡记录，再删除任务本身，避免留下孤立数据。
    @Transactional
    public void delete(Long id) {
        DailyTaskEntity entity = getTaskByIdOrThrow(id);
        reminderRepository.deleteByDailyTask(entity);
        completionRepository.deleteByTask(entity);
        taskRepository.delete(entity);
    }

    // 查询每日任务列表：按指定日期聚合当天打卡状态，并为每个任务计算连续打卡天数和保护卡数量。
    public List<DailyTaskDTO> getAll(LocalDate date) {
        LocalDate targetDate = date == null ? LocalDate.now() : date;
        Map<Long, DailyTaskCompletionEntity> completionByTaskId = completionRepository.findByTaskDate(targetDate).stream()
                .collect(Collectors.toMap(completion -> completion.getTask().getId(), Function.identity()));

        return taskRepository.findAllByOrderByCreatedAtAsc().stream()
                .map(task -> toDTO(task, completionByTaskId.get(task.getId()), targetDate))
                .collect(Collectors.toList());
    }

    // 查询某个任务的打卡日历：默认返回近一年记录，前端用它渲染绿色/黄色/补签状态。
    @Transactional(readOnly = true)
    public List<DailyTaskCompletionDTO> getCompletionCalendar(Long id, LocalDate start, LocalDate end) {
        DailyTaskEntity task = getTaskByIdOrThrow(id);
        LocalDate today = LocalDate.now();
        LocalDate startDate = start == null ? today.minusYears(1) : start;
        LocalDate endDate = end == null ? today : end;

        return completionRepository.findByTaskAndTaskDateBetweenOrderByTaskDateAsc(task, startDate, endDate).stream()
                .map(completion -> toCompletionDTO(id, completion))
                .collect(Collectors.toList());
    }

    // 明确设置某天是否打卡：用于需要指定 completed=true/false 的场景，并在完成时触发保护卡发放检查。
    @Transactional
    public DailyTaskDTO updateCompletion(Long id, LocalDate date, Boolean completed) {
        DailyTaskEntity task = getTaskByIdOrThrow(id);
        LocalDate targetDate = date == null ? LocalDate.now() : date;
        DailyTaskCompletionEntity completion = findCompletion(task, targetDate)
                .orElseGet(() -> createCompletion(task, targetDate));

        completion.setCompleted(completed);
        completion.setCompletedAt(Boolean.TRUE.equals(completed) ? LocalDateTime.now() : null);
        completion.setProtectedCompletion(false);
        markTodayReminderReadIfCompleted(task, targetDate, completed);

        DailyTaskCompletionEntity savedCompletion = completionRepository.saveAndFlush(completion);
        awardProtectionCardsIfNeeded(task, targetDate, savedCompletion);
        return toDTO(task, savedCompletion, targetDate);
    }

    // 切换某天打卡状态：前端“打卡/取消打卡”按钮调用这里，默认日期是今天。
    @Transactional
    public DailyTaskDTO toggleCompletion(Long id, LocalDate date) {
        DailyTaskEntity task = getTaskByIdOrThrow(id);
        LocalDate targetDate = date == null ? LocalDate.now() : date;
        DailyTaskCompletionEntity completion = findCompletion(task, targetDate)
                .orElseGet(() -> createCompletion(task, targetDate));

        boolean nextCompleted = !Boolean.TRUE.equals(completion.getCompleted());
        completion.setCompleted(nextCompleted);
        completion.setCompletedAt(nextCompleted ? LocalDateTime.now() : null);
        completion.setProtectedCompletion(false);
        markTodayReminderReadIfCompleted(task, targetDate, nextCompleted);

        DailyTaskCompletionEntity savedCompletion = completionRepository.saveAndFlush(completion);
        awardProtectionCardsIfNeeded(task, targetDate, savedCompletion);
        taskRepository.save(task);
        return toDTO(task, savedCompletion, targetDate);
    }

    // 使用断电保护卡补签：只能补近一年内且未完成的日期，成功后消耗 1 张保护卡并重新计算连续天数。
    @Transactional
    public DailyTaskDTO useProtectionCard(Long id, LocalDate date) {
        DailyTaskEntity task = getTaskByIdOrThrow(id);
        LocalDate targetDate = date == null ? LocalDate.now().minusDays(1) : date;
        LocalDate today = LocalDate.now();

        if (targetDate.isAfter(today)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "Protection card can not be used for a future date");
        }
        if (targetDate.isBefore(today.minusYears(1))) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "Protection card can only be used within the last year");
        }
        if (safeInt(task.getProtectionCardCount()) <= 0) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "No protection card available");
        }

        DailyTaskCompletionEntity completion = findCompletion(task, targetDate)
                .orElseGet(() -> createCompletion(task, targetDate));
        if (Boolean.TRUE.equals(completion.getCompleted())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "The date has already been completed");
        }

        task.setProtectionCardCount(safeInt(task.getProtectionCardCount()) - 1);
        completion.setCompleted(true);
        completion.setCompletedAt(LocalDateTime.now());
        completion.setProtectedCompletion(true);

        DailyTaskCompletionEntity savedCompletion = completionRepository.saveAndFlush(completion);
        awardProtectionCardsIfNeeded(task, today, null);
        taskRepository.save(task);
        return toDTO(task, findCompletion(task, today).orElse(null), today);
    }

    // 扫描今天的未完成每日任务并生成提醒：定时任务和手动扫描都可以复用。
    @Transactional
    public List<ReminderMessageDTO> scanAndCreateTodayReminders() {
        return scanAndCreateReminders(LocalDate.now());
    }

    // 扫描指定日期的未完成任务：已有提醒则复用，没有提醒则创建一条新的未读提醒。
    @Transactional
    public List<ReminderMessageDTO> scanAndCreateReminders(LocalDate reminderDate) {
        Map<Long, DailyTaskCompletionEntity> completionByTaskId = completionRepository.findByTaskDate(reminderDate).stream()
                .collect(Collectors.toMap(completion -> completion.getTask().getId(), Function.identity()));

        return taskRepository.findByEnabledTrueOrderByCreatedAtAsc().stream()
                .filter(task -> {
                    DailyTaskCompletionEntity completion = completionByTaskId.get(task.getId());
                    return completion == null || !Boolean.TRUE.equals(completion.getCompleted());
                })
                .map(task -> getOrCreateReminder(task, reminderDate))
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    // 查询提醒消息：unreadOnly=true 时只返回未读提醒，否则返回全部提醒。
    public List<ReminderMessageDTO> getReminderMessages(Boolean unreadOnly) {
        List<ReminderMessageEntity> messages = Boolean.TRUE.equals(unreadOnly)
                ? reminderRepository.findByReadFalseOrderByCreatedAtDesc()
                : reminderRepository.findAllByOrderByCreatedAtDesc();

        return messages.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    // 标记单条提醒为已读。
    @Transactional
    public ReminderMessageDTO markReminderRead(Long id) {
        ReminderMessageEntity message = reminderRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.REMINDER_MESSAGE_NOT_FOUND, "Reminder message not found: " + id));
        message.setRead(true);
        return toDTO(reminderRepository.save(message));
    }

    // 标记所有未读提醒为已读。
    @Transactional
    public void markAllReminderRead() {
        List<ReminderMessageEntity> messages = reminderRepository.findByReadFalseOrderByCreatedAtDesc();
        messages.forEach(message -> message.setRead(true));
        reminderRepository.saveAll(messages);
    }

    // 根据任务 id 查询任务；不存在时抛业务异常，让 Controller 返回统一错误结果。
    private DailyTaskEntity getTaskByIdOrThrow(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.DAILY_TASK_NOT_FOUND, "Daily task not found: " + id));
    }

    // 查询某个任务在某天的打卡记录。
    private java.util.Optional<DailyTaskCompletionEntity> findCompletion(DailyTaskEntity task, LocalDate date) {
        return completionRepository.findByTaskAndTaskDate(task, date);
    }

    // 创建一条默认未完成的打卡记录，后续再由调用方决定是否设置为已完成。
    private DailyTaskCompletionEntity createCompletion(DailyTaskEntity task, LocalDate date) {
        DailyTaskCompletionEntity completion = new DailyTaskCompletionEntity();
        completion.setTask(task);
        completion.setTaskDate(date);
        completion.setCompleted(false);
        return completion;
    }

    // 获取或创建提醒：保证同一个任务同一天只产生一条提醒。
    private ReminderMessageEntity getOrCreateReminder(DailyTaskEntity task, LocalDate reminderDate) {
        return reminderRepository.findByDailyTaskAndReminderDate(task, reminderDate)
                .orElseGet(() -> {
                    ReminderMessageEntity message = new ReminderMessageEntity();
                    message.setDailyTask(task);
                    message.setReminderDate(reminderDate);
                    message.setTitle("Daily task reminder");
                    message.setContent("Daily task is not completed yet: " + task.getTitle());
                    message.setRead(false);
                    return reminderRepository.save(message);
                });
    }

    // 如果某天任务已经完成，就把当天对应提醒自动标记为已读。
    private void markTodayReminderReadIfCompleted(DailyTaskEntity task, LocalDate taskDate, Boolean completed) {
        if (!Boolean.TRUE.equals(completed)) {
            return;
        }

        reminderRepository.findByDailyTaskAndReminderDate(task, taskDate)
                .ifPresent(message -> {
                    message.setRead(true);
                    reminderRepository.save(message);
                });
    }

    // 将每日任务实体转换成前端需要的 DTO，同时补充当天完成状态、连续天数和保护卡数量。
    private DailyTaskDTO toDTO(DailyTaskEntity entity, DailyTaskCompletionEntity completion, LocalDate taskDate) {
        DailyTaskDTO dto = new DailyTaskDTO();
        dto.setId(String.valueOf(entity.getId()));
        dto.setTitle(entity.getTitle());
        dto.setDescription(entity.getDescription());
        dto.setEnabled(entity.getEnabled());
        dto.setTaskDate(taskDate);
        dto.setCompletedToday(completion != null && Boolean.TRUE.equals(completion.getCompleted()));
        dto.setStreakDays(calculateStreakDays(entity, taskDate, completion));
        dto.setProtectionCardCount(safeInt(entity.getProtectionCardCount()));
        dto.setCompletedAt(completion == null ? null : completion.getCompletedAt());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        return dto;
    }

    // 计算连续打卡天数：只统计近一年记录，从目标日期往前连续数；如果目标日没打卡，则从前一天开始数。
    private int calculateStreakDays(DailyTaskEntity task, LocalDate date, DailyTaskCompletionEntity currentCompletion) {
        LocalDate earliestDate = date.minusYears(1);
        Set<LocalDate> completedDates = completionRepository.findByTaskAndCompletedTrueAndTaskDateBetweenOrderByTaskDateDesc(task, earliestDate, date).stream()
                .map(DailyTaskCompletionEntity::getTaskDate)
                .collect(Collectors.toSet());

        if (currentCompletion != null && Boolean.TRUE.equals(currentCompletion.getCompleted())) {
            completedDates.add(currentCompletion.getTaskDate());
        }

        LocalDate cursor = completedDates.contains(date) ? date : date.minusDays(1);
        int streak = 0;

        while (completedDates.contains(cursor)) {
            streak++;
            cursor = cursor.minusDays(1);
        }

        return streak;
    }

    // 连续打卡奖励：每达到一个新的 7 天倍数，就增加对应数量的断电保护卡，并记录已发放到第几周。
    private void awardProtectionCardsIfNeeded(DailyTaskEntity task, LocalDate date, DailyTaskCompletionEntity currentCompletion) {
        int streakDays = calculateStreakDays(task, date, currentCompletion);
        int completedWeeks = streakDays / 7;
        int awardedWeeks = safeInt(task.getAwardedProtectionWeeks());
        if (completedWeeks <= awardedWeeks) {
            return;
        }

        int newCards = completedWeeks - awardedWeeks;
        task.setProtectionCardCount(safeInt(task.getProtectionCardCount()) + newCards);
        task.setAwardedProtectionWeeks(completedWeeks);
    }

    // 空整数兜底：兼容旧数据或自动加列后已有记录字段为 null 的情况。
    private int safeInt(Integer value) {
        return value == null ? 0 : value;
    }

    // 将打卡记录转换成日历 DTO，包含是否是保护卡补签。
    private DailyTaskCompletionDTO toCompletionDTO(Long taskId, DailyTaskCompletionEntity entity) {
        DailyTaskCompletionDTO dto = new DailyTaskCompletionDTO();
        dto.setTaskId(String.valueOf(taskId));
        dto.setTaskDate(entity.getTaskDate());
        dto.setCompleted(entity.getCompleted());
        dto.setProtectedCompletion(entity.getProtectedCompletion());
        dto.setCompletedAt(entity.getCompletedAt());
        return dto;
    }

    // 将提醒实体转换成前端展示用 DTO。
    private ReminderMessageDTO toDTO(ReminderMessageEntity entity) {
        ReminderMessageDTO dto = new ReminderMessageDTO();
        dto.setId(String.valueOf(entity.getId()));
        dto.setDailyTaskId(String.valueOf(entity.getDailyTask().getId()));
        dto.setReminderDate(entity.getReminderDate());
        dto.setTitle(entity.getTitle());
        dto.setContent(entity.getContent());
        dto.setRead(entity.getRead());
        dto.setCreatedAt(entity.getCreatedAt());
        return dto;
    }
}
