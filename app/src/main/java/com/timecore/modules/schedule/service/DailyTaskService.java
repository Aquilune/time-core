package com.timecore.modules.schedule.service;

import com.timecore.common.exception.BusinessException;
import com.timecore.common.exception.ErrorCode;
import com.timecore.modules.schedule.model.CreateDailyTaskRequest;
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

    @Transactional
    public DailyTaskDTO updateCompletion(Long id, LocalDate date, Boolean completed) {
        DailyTaskEntity task = getTaskByIdOrThrow(id);
        LocalDate targetDate = date == null ? LocalDate.now() : date;
        DailyTaskCompletionEntity completion = findCompletion(task, targetDate)
                .orElseGet(() -> createCompletion(task, targetDate));

        completion.setCompleted(completed);
        completion.setCompletedAt(Boolean.TRUE.equals(completed) ? LocalDateTime.now() : null);
        markTodayReminderReadIfCompleted(task, targetDate, completed);

        return toDTO(task, completionRepository.save(completion), targetDate);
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
        markTodayReminderReadIfCompleted(task, targetDate, nextCompleted);

        return toDTO(task, completionRepository.save(completion), targetDate);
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
        dto.setCompletedAt(completion == null ? null : completion.getCompletedAt());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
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
