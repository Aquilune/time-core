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

    @Transactional
    public DailyTaskDTO update(Long id, UpdateDailyTaskRequest request) {
        DailyTaskEntity entity = getTaskByIdOrThrow(id);
        entity.setTitle(request.getTitle());
        entity.setDescription(request.getDescription());
        entity.setEnabled(request.getEnabled());
        return toDTO(taskRepository.save(entity), findCompletion(entity, LocalDate.now()).orElse(null), LocalDate.now());
    }

    @Transactional
    public void delete(Long id) {
        DailyTaskEntity entity = getTaskByIdOrThrow(id);
        reminderRepository.deleteByDailyTask(entity);
        completionRepository.deleteByTask(entity);
        taskRepository.delete(entity);
    }

    public List<DailyTaskDTO> getAll(LocalDate date) {
        LocalDate targetDate = date == null ? LocalDate.now() : date;
        Map<Long, DailyTaskCompletionEntity> completionByTaskId = completionRepository.findByTaskDate(targetDate).stream()
                .collect(Collectors.toMap(completion -> completion.getTask().getId(), Function.identity()));

        return taskRepository.findAllByOrderByCreatedAtAsc().stream()
                .map(task -> toDTO(task, completionByTaskId.get(task.getId()), targetDate))
                .collect(Collectors.toList());
    }

    public List<DailyTaskCompletionDTO> getCompletionCalendar(Long id, LocalDate start, LocalDate end) {
        DailyTaskEntity task = getTaskByIdOrThrow(id);
        LocalDate today = LocalDate.now();
        LocalDate startDate = start == null ? today.minusYears(1) : start;
        LocalDate endDate = end == null ? today : end;

        return completionRepository.findByTaskAndTaskDateBetweenOrderByTaskDateAsc(task, startDate, endDate).stream()
                .map(this::toCompletionDTO)
                .collect(Collectors.toList());
    }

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

    @Transactional
    public List<ReminderMessageDTO> scanAndCreateTodayReminders() {
        return scanAndCreateReminders(LocalDate.now());
    }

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

    public List<ReminderMessageDTO> getReminderMessages(Boolean unreadOnly) {
        List<ReminderMessageEntity> messages = Boolean.TRUE.equals(unreadOnly)
                ? reminderRepository.findByReadFalseOrderByCreatedAtDesc()
                : reminderRepository.findAllByOrderByCreatedAtDesc();

        return messages.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public ReminderMessageDTO markReminderRead(Long id) {
        ReminderMessageEntity message = reminderRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.REMINDER_MESSAGE_NOT_FOUND, "Reminder message not found: " + id));
        message.setRead(true);
        return toDTO(reminderRepository.save(message));
    }

    @Transactional
    public void markAllReminderRead() {
        List<ReminderMessageEntity> messages = reminderRepository.findByReadFalseOrderByCreatedAtDesc();
        messages.forEach(message -> message.setRead(true));
        reminderRepository.saveAll(messages);
    }

    private DailyTaskEntity getTaskByIdOrThrow(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.DAILY_TASK_NOT_FOUND, "Daily task not found: " + id));
    }

    private java.util.Optional<DailyTaskCompletionEntity> findCompletion(DailyTaskEntity task, LocalDate date) {
        return completionRepository.findByTaskAndTaskDate(task, date);
    }

    private DailyTaskCompletionEntity createCompletion(DailyTaskEntity task, LocalDate date) {
        DailyTaskCompletionEntity completion = new DailyTaskCompletionEntity();
        completion.setTask(task);
        completion.setTaskDate(date);
        completion.setCompleted(false);
        return completion;
    }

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

    private int safeInt(Integer value) {
        return value == null ? 0 : value;
    }

    private DailyTaskCompletionDTO toCompletionDTO(DailyTaskCompletionEntity entity) {
        DailyTaskCompletionDTO dto = new DailyTaskCompletionDTO();
        dto.setTaskId(String.valueOf(entity.getTask().getId()));
        dto.setTaskDate(entity.getTaskDate());
        dto.setCompleted(entity.getCompleted());
        dto.setProtectedCompletion(entity.getProtectedCompletion());
        dto.setCompletedAt(entity.getCompletedAt());
        return dto;
    }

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
