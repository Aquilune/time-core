package com.timecore.modules.schedule.repository;

import com.timecore.modules.schedule.model.DailyTaskEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DailyTaskRepository extends JpaRepository<DailyTaskEntity, Long> {

    List<DailyTaskEntity> findByEnabledTrueOrderByCreatedAtAsc();

    List<DailyTaskEntity> findAllByOrderByCreatedAtAsc();
}
