package com.timecore.modules.aiplan.service;

import com.timecore.common.exception.BusinessException;
import com.timecore.common.exception.ErrorCode;
import com.timecore.modules.aiplan.model.LearningPlanApplyRequest;
import com.timecore.modules.aiplan.model.LearningPlanDTO;
import com.timecore.modules.aiplan.model.LearningPlanEntity;
import com.timecore.modules.aiplan.model.LearningPlanItemEntity;
import com.timecore.modules.aiplan.repository.LearningPlanItemRepository;
import com.timecore.modules.aiplan.repository.LearningPlanRepository;
import com.timecore.modules.schedule.model.CreateDailyTaskRequest;
import com.timecore.modules.schedule.model.CreateScheduleRequest;
import com.timecore.modules.schedule.model.DailyTaskDTO;
import com.timecore.modules.schedule.model.ScheduleDTO;
import com.timecore.modules.schedule.service.DailyTaskService;
import com.timecore.modules.schedule.service.ScheduleService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 学习计划应用服务。
 *
 * <p>AI 生成的计划一开始只是“草稿计划”，方便用户预览和调整。
 * 用户确认后，本服务把它转换成系统里的真实日程/每日任务。</p>
 */
@Service
public class LearningPlanApplyService {

    /**
     * 学习计划主表访问对象。
     */
    private final LearningPlanRepository planRepository;

    /**
     * 学习计划明细表访问对象。
     */
    private final LearningPlanItemRepository itemRepository;

    /**
     * 日程模块服务，用于真正创建日程。
     */
    private final ScheduleService scheduleService;

    /**
     * 每日任务模块服务，用于创建每日任务。
     */
    private final DailyTaskService dailyTaskService;

    /**
     * 复用生成服务里的 toDTO 方法，把应用后的实体转回前端 DTO。
     */
    private final LearningPlanGenerateService generateService;

    public LearningPlanApplyService(
            LearningPlanRepository planRepository,
            LearningPlanItemRepository itemRepository,
            ScheduleService scheduleService,
            DailyTaskService dailyTaskService,
            LearningPlanGenerateService generateService
    ) {
        this.planRepository = planRepository;
        this.itemRepository = itemRepository;
        this.scheduleService = scheduleService;
        this.dailyTaskService = dailyTaskService;
        this.generateService = generateService;
    }

    /**
     * 应用某个学习计划。
     *
     * <p>@Transactional 保证：如果中途创建日程或每日任务失败，数据库会回滚，
     * 避免出现“计划显示已应用，但实际只创建了一半日程”的情况。</p>
     */
    @Transactional
    public LearningPlanDTO apply(Long id, LearningPlanApplyRequest request) {
        LearningPlanEntity plan = planRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "学习计划不存在: " + id));
        List<LearningPlanItemEntity> items = itemRepository.findByPlanOrderByDayIndexAscStartTimeAsc(plan);

        // 默认应用到日程；每日任务需要用户主动选择。
        boolean applySchedules = request == null || !Boolean.FALSE.equals(request.getApplySchedules());
        boolean applyDailyTasks = request != null && Boolean.TRUE.equals(request.getApplyDailyTasks());

        if (applySchedules) {
            for (LearningPlanItemEntity item : items) {
                if (item.getScheduleId() != null) {
                    continue;
                }
                ScheduleDTO schedule = scheduleService.create(toScheduleRequest(item));
                item.setScheduleId(Long.valueOf(schedule.getId()));
                item.setApplied(true);
            }
        }

        if (applyDailyTasks && plan.getDailyTaskId() == null) {
            DailyTaskDTO dailyTask = dailyTaskService.create(toDailyTaskRequest(plan));
            plan.setDailyTaskId(Long.valueOf(dailyTask.getId()));
        }

        boolean allSchedulesApplied = items.stream().allMatch(item -> item.getScheduleId() != null);
        plan.setStatus(allSchedulesApplied ? "APPLIED" : "DRAFT");
        planRepository.save(plan);
        itemRepository.saveAll(items);
        return generateService.toDTO(plan, items);
    }

    /**
     * 把学习计划明细转换成日程创建请求。
     */
    private CreateScheduleRequest toScheduleRequest(LearningPlanItemEntity item) {
        CreateScheduleRequest request = new CreateScheduleRequest();
        request.setTitle(item.getTitle());
        request.setDescription(item.getDescription());
        request.setLocation("AI 学习计划");
        request.setCategory(item.getCategory());
        request.setPriority(item.getPriority());
        request.setDate(item.getPlanDate());
        request.setStartTime(item.getStartTime());
        request.setEndTime(item.getEndTime());
        return request;
    }

    private CreateDailyTaskRequest toDailyTaskRequest(LearningPlanEntity plan) {
        CreateDailyTaskRequest request = new CreateDailyTaskRequest();
        request.setTitle("学习《" + displaySourceName(plan) + "》");
        request.setDescription("来自 AI 学习计划：" + plan.getTitle());
        return request;
    }

    private String displaySourceName(LearningPlanEntity plan) {
        String filename = plan.getSourceFilename();
        if (filename == null || filename.isBlank()) {
            return plan.getTitle();
        }
        return filename.replaceFirst("\\.[^.]+$", "");
    }
}
