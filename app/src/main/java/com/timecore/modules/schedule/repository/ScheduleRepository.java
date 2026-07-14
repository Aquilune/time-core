package com.timecore.modules.schedule.repository;

import com.timecore.modules.schedule.model.ScheduleCategory;
import com.timecore.modules.schedule.model.ScheduleEntity;
import com.timecore.modules.schedule.model.SchedulePriority;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ScheduleRepository extends JpaRepository<ScheduleEntity, Long> {

    List<ScheduleEntity> findByStartTimeBetweenOrderByStartTimeAsc(LocalDateTime start, LocalDateTime end);

    List<ScheduleEntity> findByCategoryOrderByStartTimeAsc(ScheduleCategory category);

    List<ScheduleEntity> findByPriorityOrderByStartTimeAsc(SchedulePriority priority);

    List<ScheduleEntity> findByCompletedOrderByStartTimeAsc(Boolean completed);

    List<ScheduleEntity> findAllByOrderByStartTimeAsc();
}
