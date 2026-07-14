package com.timecore.modules.schedule.repository;

import com.timecore.modules.schedule.model.DailyTaskEntity;
import com.timecore.modules.schedule.model.ReminderMessageEntity;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ReminderMessageRepository extends JpaRepository<ReminderMessageEntity, Long> {

    Optional<ReminderMessageEntity> findByDailyTaskAndReminderDate(DailyTaskEntity dailyTask, LocalDate reminderDate);

    List<ReminderMessageEntity> findByReadFalseOrderByCreatedAtDesc();

    List<ReminderMessageEntity> findAllByOrderByCreatedAtDesc();

    void deleteByDailyTask(DailyTaskEntity dailyTask);
}
