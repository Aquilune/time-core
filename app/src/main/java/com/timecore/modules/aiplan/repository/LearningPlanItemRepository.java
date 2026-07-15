package com.timecore.modules.aiplan.repository;

import com.timecore.modules.aiplan.model.LearningPlanEntity;
import com.timecore.modules.aiplan.model.LearningPlanItemEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LearningPlanItemRepository extends JpaRepository<LearningPlanItemEntity, Long> {
    List<LearningPlanItemEntity> findByPlanOrderByDayIndexAscStartTimeAsc(LearningPlanEntity plan);

    void deleteByPlan(LearningPlanEntity plan);
}
