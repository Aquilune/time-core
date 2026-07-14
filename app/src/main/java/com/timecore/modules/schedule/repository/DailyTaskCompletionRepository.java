package com.timecore.modules.schedule.repository;

import com.timecore.modules.schedule.model.DailyTaskCompletionEntity;
import com.timecore.modules.schedule.model.DailyTaskEntity;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DailyTaskCompletionRepository extends JpaRepository<DailyTaskCompletionEntity, Long> {

    Optional<DailyTaskCompletionEntity> findByTaskAndTaskDate(DailyTaskEntity task, LocalDate taskDate);

    List<DailyTaskCompletionEntity> findByTaskDate(LocalDate taskDate);

    List<DailyTaskCompletionEntity> findByTaskAndTaskDateBetweenOrderByTaskDateAsc(DailyTaskEntity task, LocalDate start, LocalDate end);

    List<DailyTaskCompletionEntity> findByTaskAndCompletedTrueOrderByTaskDateDesc(DailyTaskEntity task);

    List<DailyTaskCompletionEntity> findByTaskAndCompletedTrueAndTaskDateBetweenOrderByTaskDateDesc(DailyTaskEntity task, LocalDate start, LocalDate end);

    void deleteByTask(DailyTaskEntity task);
}
