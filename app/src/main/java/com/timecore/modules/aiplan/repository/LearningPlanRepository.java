package com.timecore.modules.aiplan.repository;

import com.timecore.modules.aiplan.model.LearningPlanEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LearningPlanRepository extends JpaRepository<LearningPlanEntity, Long> {
    List<LearningPlanEntity> findAllByOrderByCreatedAtDesc();
}
