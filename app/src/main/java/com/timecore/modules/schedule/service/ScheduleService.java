package com.timecore.modules.schedule.service;

import com.timecore.common.exception.BusinessException;
import com.timecore.common.exception.ErrorCode;
import com.timecore.modules.schedule.model.CreateScheduleRequest;
import com.timecore.modules.schedule.model.ScheduleCategory;
import com.timecore.modules.schedule.model.ScheduleDTO;
import com.timecore.modules.schedule.model.ScheduleEntity;
import com.timecore.modules.schedule.model.SchedulePriority;
import com.timecore.modules.schedule.model.UpdateScheduleRequest;
import com.timecore.modules.schedule.repository.ScheduleRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ScheduleService {

    private final ScheduleRepository repository;

    public ScheduleService(ScheduleRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public ScheduleDTO create(CreateScheduleRequest request) {
        validateTimeRange(request);

        ScheduleEntity entity = new ScheduleEntity();
        fillEntity(entity, request);
        entity.setCompleted(false);

        return toDTO(repository.save(entity));
    }

    @Transactional
    public ScheduleDTO update(Long id, UpdateScheduleRequest request) {
        validateTimeRange(request);

        ScheduleEntity entity = getByIdOrThrow(id);
        fillEntity(entity, request);

        return toDTO(repository.save(entity));
    }

    @Transactional
    public void delete(Long id) {
        ScheduleEntity entity = getByIdOrThrow(id);
        repository.delete(entity);
    }

    @Transactional
    public ScheduleDTO updateCompleted(Long id, Boolean completed) {
        ScheduleEntity entity = getByIdOrThrow(id);
        entity.setCompleted(completed);
        return toDTO(repository.save(entity));
    }

    @Transactional
    public ScheduleDTO toggleCompleted(Long id) {
        ScheduleEntity entity = getByIdOrThrow(id);
        entity.setCompleted(!Boolean.TRUE.equals(entity.getCompleted()));
        return toDTO(repository.save(entity));
    }

    public ScheduleDTO getById(Long id) {
        return toDTO(getByIdOrThrow(id));
    }

    public List<ScheduleDTO> getAll(
            ScheduleCategory category,
            SchedulePriority priority,
            Boolean completed,
            LocalDateTime start,
            LocalDateTime end
    ) {
        List<ScheduleEntity> entities;

        if (start != null && end != null) {
            entities = repository.findByStartTimeBetweenOrderByStartTimeAsc(start, end);
        } else if (category != null) {
            entities = repository.findByCategoryOrderByStartTimeAsc(category);
        } else if (priority != null) {
            entities = repository.findByPriorityOrderByStartTimeAsc(priority);
        } else if (completed != null) {
            entities = repository.findByCompletedOrderByStartTimeAsc(completed);
        } else {
            entities = repository.findAllByOrderByStartTimeAsc();
        }

        return entities.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    private ScheduleEntity getByIdOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.SCHEDULE_NOT_FOUND, "日程不存在: " + id));
    }

    private void fillEntity(ScheduleEntity entity, CreateScheduleRequest request) {
        entity.setTitle(request.getTitle());
        entity.setDescription(request.getDescription());
        entity.setLocation(request.getLocation());
        entity.setCategory(request.getCategory());
        entity.setPriority(request.getPriority());
        entity.setStartTime(LocalDateTime.of(request.getDate(), request.getStartTime()));
        entity.setEndTime(LocalDateTime.of(request.getDate(), request.getEndTime()));
    }

    private void validateTimeRange(CreateScheduleRequest request) {
        if (!request.getEndTime().isAfter(request.getStartTime())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "结束时间必须晚于开始时间");
        }
    }

    private ScheduleDTO toDTO(ScheduleEntity entity) {
        ScheduleDTO dto = new ScheduleDTO();
        dto.setId(String.valueOf(entity.getId()));
        dto.setTitle(entity.getTitle());
        dto.setDescription(entity.getDescription());
        dto.setLocation(entity.getLocation());
        dto.setCategory(entity.getCategory());
        dto.setPriority(entity.getPriority());
        dto.setStart(entity.getStartTime());
        dto.setEnd(entity.getEndTime());
        dto.setCompleted(entity.getCompleted());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        return dto;
    }
}
