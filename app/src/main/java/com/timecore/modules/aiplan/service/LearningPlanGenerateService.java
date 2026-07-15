package com.timecore.modules.aiplan.service;

import com.timecore.common.ai.LlmProviderRegistry;
import com.timecore.common.ai.PromptSecurityConstants;
import com.timecore.common.ai.StructuredOutputInvoker;
import com.timecore.common.exception.BusinessException;
import com.timecore.common.exception.ErrorCode;
import com.timecore.modules.aiplan.model.LearningPlanAiResult;
import com.timecore.modules.aiplan.model.LearningPlanAiTask;
import com.timecore.modules.aiplan.model.LearningPlanDTO;
import com.timecore.modules.aiplan.model.LearningPlanEntity;
import com.timecore.modules.aiplan.model.LearningPlanItemDTO;
import com.timecore.modules.aiplan.model.LearningPlanItemEntity;
import com.timecore.modules.aiplan.model.LearningPlanItemUpdateRequest;
import com.timecore.modules.aiplan.model.LearningPlanUpdateRequest;
import com.timecore.modules.aiplan.repository.LearningPlanItemRepository;
import com.timecore.modules.aiplan.repository.LearningPlanRepository;
import com.timecore.modules.schedule.model.ScheduleCategory;
import com.timecore.modules.schedule.model.SchedulePriority;
import com.timecore.modules.schedule.model.UpdateScheduleRequest;
import com.timecore.modules.schedule.service.DailyTaskService;
import com.timecore.modules.schedule.service.ScheduleService;
import java.time.LocalDate;
import java.time.LocalTime;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * 学习计划生成服务。
 *
 * <p>它把“上传的学习资料”转换成“可预览、可一键应用到日程的学习计划”。</p>
 *
 * <p>完整流程：
 * 1. 使用 LearningDocumentParseService 解析 PDF/Markdown/Word 等文件文本。
 * 2. 如果 AI 开关开启，调用 Spring AI 生成结构化学习计划。
 * 3. 如果 AI 未开启或调用失败，走本地规则兜底生成。
 * 4. 把计划和每天的任务保存到数据库。
 * 5. 返回 DTO 给前端预览。</p>
 */
@Service
public class LearningPlanGenerateService {

    private static final Logger log = LoggerFactory.getLogger(LearningPlanGenerateService.class);

    /**
     * 限制最大计划天数，避免一次生成太多日程。
     */
    private static final int MAX_DAYS = 60;

    /**
     * 每天最少学习时间，避免生成 0 分钟或过短任务。
     */
    private static final int MIN_DAILY_MINUTES = 20;

    /**
     * 送给 AI 的最大资料长度。
     *
     * <p>大模型上下文长度有限，且输入越长越慢、越贵。
     * 这里先做一个简单截断，后续可以升级为分段摘要/RAG。</p>
     */
    private static final int MAX_AI_DOCUMENT_CHARS = 24_000;

    /**
     * 文件解析服务，负责把上传文件解析成纯文本。
     */
    private final LearningDocumentParseService parseService;

    /**
     * 学习计划主表 Repository。
     */
    private final LearningPlanRepository planRepository;

    /**
     * 学习计划每日任务明细 Repository。
     */
    private final LearningPlanItemRepository itemRepository;

    /**
     * AI Provider 注册中心，用它获取 Spring AI ChatClient。
     */
    private final LlmProviderRegistry providerRegistry;

    /**
     * 结构化输出调用器，封装“调用模型并转换为 DTO”的通用逻辑。
     */
    private final StructuredOutputInvoker structuredOutputInvoker;

    /**
     * Spring 资源加载器，用来读取 classpath 下的 prompt 模板。
     */
    private final ResourceLoader resourceLoader;
    private final ScheduleService scheduleService;
    private final DailyTaskService dailyTaskService;

    public LearningPlanGenerateService(
            LearningDocumentParseService parseService,
            LearningPlanRepository planRepository,
            LearningPlanItemRepository itemRepository,
            LlmProviderRegistry providerRegistry,
            StructuredOutputInvoker structuredOutputInvoker,
            ResourceLoader resourceLoader,
            ScheduleService scheduleService,
            DailyTaskService dailyTaskService
    ) {
        this.parseService = parseService;
        this.planRepository = planRepository;
        this.itemRepository = itemRepository;
        this.providerRegistry = providerRegistry;
        this.structuredOutputInvoker = structuredOutputInvoker;
        this.resourceLoader = resourceLoader;
        this.scheduleService = scheduleService;
        this.dailyTaskService = dailyTaskService;
    }

    @Transactional
    public LearningPlanDTO generate(
            MultipartFile file,
            String goal,
            LocalDate startDate,
            Integer days,
            Integer dailyMinutes,
            String difficulty
    ) {
        // 1. 标准化用户输入。Controller 传来的参数可能为空，这里统一给默认值。
        LocalDate safeStartDate = startDate == null ? LocalDate.now() : startDate;
        int safeDays = normalizeDays(days);
        int safeDailyMinutes = Math.max(MIN_DAILY_MINUTES, dailyMinutes == null ? 90 : dailyMinutes);

        // 2. 解析文件。这里得到的是纯文本，后续才会交给 AI 或本地规则处理。
        String content = parseService.parse(file);
        content = sanitizeExtractedText(content);
        if (content.isBlank()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "学习资料中没有解析出有效文本");
        }

        // 3. 生成计划。AI 可用时走 AI，不可用时自动回退到本地规则。
        LearningPlanAiResult aiResult = generateWithAiOrFallback(content, goal, safeStartDate, safeDays, safeDailyMinutes, difficulty);

        // 4. 保存学习计划主表。
        LearningPlanEntity plan = new LearningPlanEntity();
        plan.setTitle(nonBlank(aiResult.getTitle(), buildTitle(file.getOriginalFilename(), goal, safeDays)));
        plan.setSummary(nonBlank(aiResult.getSummary(), buildSummary(content, safeDays, safeDailyMinutes, difficulty)));
        plan.setSourceFilename(file.getOriginalFilename());
        plan.setGoal(goal);
        plan.setStartDate(safeStartDate);
        plan.setDays(safeDays);
        plan.setDailyMinutes(safeDailyMinutes);
        plan.setDifficulty(difficulty == null || difficulty.isBlank() ? "beginner" : difficulty);
        plan.setStatus("DRAFT");
        LearningPlanEntity savedPlan = planRepository.save(plan);

        // 5. 保存学习计划每日明细。
        // 注意：这里还没有真正写入 schedule 表，用户点击“一键应用”后才会生成日程。
        List<LearningPlanItemEntity> items = new ArrayList<>();
        LocalTime startTime = LocalTime.of(19, 30);
        LocalTime endTime = startTime.plusMinutes(safeDailyMinutes);
        for (int index = 0; index < safeDays; index++) {
            LearningPlanAiTask aiTask = pickAiTask(aiResult, index + 1);
            String title = aiTask == null ? "学习：" + extractTopics(content, safeDays).get(index) : aiTask.getTitle();
            String description = aiTask == null ? buildDescription(title, index + 1, safeDays) : aiTask.getDescription();
            LearningPlanItemEntity item = new LearningPlanItemEntity();
            item.setPlan(savedPlan);
            item.setDayIndex(index + 1);
            item.setPlanDate(safeStartDate.plusDays(index));
            item.setTitle(nonBlank(title, "学习任务 " + (index + 1)));
            item.setDescription(nonBlank(description, buildDescription(title, index + 1, safeDays)));
            item.setStartTime(startTime);
            item.setEndTime(endTime);
            item.setCategory(ScheduleCategory.STUDY);
            item.setPriority(resolvePriority(aiTask == null ? null : aiTask.getPriority(), index));
            item.setDailyTask(aiTask != null && Boolean.TRUE.equals(aiTask.getDailyTask()));
            item.setApplied(false);
            items.add(item);
        }
        itemRepository.saveAll(items);

        // 6. 转成前端需要的 DTO。
        return toDTO(savedPlan, items);
    }

    public LearningPlanDTO getById(Long id) {
        LearningPlanEntity plan = planRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "学习计划不存在: " + id));
        return toDTO(plan, itemRepository.findByPlanOrderByDayIndexAscStartTimeAsc(plan));
    }

    public List<LearningPlanDTO> list() {
        return planRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(plan -> toDTO(plan, itemRepository.findByPlanOrderByDayIndexAscStartTimeAsc(plan)))
                .collect(Collectors.toList());
    }

    @Transactional
    public LearningPlanDTO update(Long id, LearningPlanUpdateRequest request) {
        LearningPlanEntity plan = planRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "学习计划不存在: " + id));
        List<LearningPlanItemEntity> items = itemRepository.findByPlanOrderByDayIndexAscStartTimeAsc(plan);

        plan.setTitle(nonBlank(request.getTitle(), plan.getTitle()));
        plan.setSummary(nonBlank(request.getSummary(), plan.getSummary()));
        plan.setGoal(request.getGoal());
        plan.setStartDate(request.getStartDate() == null ? plan.getStartDate() : request.getStartDate());
        plan.setDays(request.getDays() == null ? plan.getDays() : normalizeDays(request.getDays()));
        plan.setDailyMinutes(request.getDailyMinutes() == null
                ? plan.getDailyMinutes()
                : Math.max(MIN_DAILY_MINUTES, request.getDailyMinutes()));
        plan.setDifficulty(nonBlank(request.getDifficulty(), plan.getDifficulty()));

        if (request.getItems() != null && !request.getItems().isEmpty()) {
            Map<Long, LearningPlanItemEntity> itemById = items.stream()
                    .collect(Collectors.toMap(LearningPlanItemEntity::getId, item -> item));
            for (LearningPlanItemUpdateRequest itemRequest : request.getItems()) {
                Long itemId = parseId(itemRequest.getId(), "学习计划明细 id 不正确");
                LearningPlanItemEntity item = itemById.get(itemId);
                if (item == null) {
                    throw new BusinessException(ErrorCode.NOT_FOUND, "学习计划明细不存在: " + itemRequest.getId());
                }
                updateItem(item, itemRequest);
                syncLinkedSchedule(item);
            }
            itemRepository.saveAll(items);
        }

        LearningPlanEntity savedPlan = planRepository.save(plan);
        return toDTO(savedPlan, itemRepository.findByPlanOrderByDayIndexAscStartTimeAsc(savedPlan));
    }

    @Transactional
    public void delete(Long id) {
        LearningPlanEntity plan = planRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "学习计划不存在: " + id));
        List<LearningPlanItemEntity> items = itemRepository.findByPlanOrderByDayIndexAscStartTimeAsc(plan);

        for (LearningPlanItemEntity item : items) {
            if (item.getScheduleId() != null) {
                deleteLinkedSchedule(item.getScheduleId());
            }
        }
        if (plan.getDailyTaskId() != null) {
            deleteLinkedDailyTask(plan.getDailyTaskId());
        }

        itemRepository.deleteByPlan(plan);
        planRepository.delete(plan);
    }

    LearningPlanDTO toDTO(LearningPlanEntity plan, List<LearningPlanItemEntity> items) {
        LearningPlanDTO dto = new LearningPlanDTO();
        dto.setId(String.valueOf(plan.getId()));
        dto.setTitle(plan.getTitle());
        dto.setSummary(plan.getSummary());
        dto.setSourceFilename(plan.getSourceFilename());
        dto.setGoal(plan.getGoal());
        dto.setStartDate(plan.getStartDate());
        dto.setDays(plan.getDays());
        dto.setDailyMinutes(plan.getDailyMinutes());
        dto.setDifficulty(plan.getDifficulty());
        dto.setStatus(plan.getStatus());
        dto.setDailyTaskId(plan.getDailyTaskId() == null ? null : String.valueOf(plan.getDailyTaskId()));
        dto.setCreatedAt(plan.getCreatedAt());
        dto.setUpdatedAt(plan.getUpdatedAt());
        dto.setItems(items.stream().map(this::toItemDTO).collect(Collectors.toList()));
        return dto;
    }

    private LearningPlanItemDTO toItemDTO(LearningPlanItemEntity entity) {
        LearningPlanItemDTO dto = new LearningPlanItemDTO();
        dto.setId(String.valueOf(entity.getId()));
        dto.setDayIndex(entity.getDayIndex());
        dto.setPlanDate(entity.getPlanDate());
        dto.setTitle(entity.getTitle());
        dto.setDescription(entity.getDescription());
        dto.setStartTime(entity.getStartTime());
        dto.setEndTime(entity.getEndTime());
        dto.setCategory(entity.getCategory());
        dto.setPriority(entity.getPriority());
        dto.setDailyTask(entity.getDailyTask());
        dto.setApplied(entity.getApplied());
        dto.setScheduleId(entity.getScheduleId() == null ? null : String.valueOf(entity.getScheduleId()));
        return dto;
    }

    private void updateItem(LearningPlanItemEntity item, LearningPlanItemUpdateRequest request) {
        item.setDayIndex(request.getDayIndex() == null ? item.getDayIndex() : request.getDayIndex());
        item.setPlanDate(request.getPlanDate() == null ? item.getPlanDate() : request.getPlanDate());
        item.setTitle(nonBlank(request.getTitle(), item.getTitle()));
        item.setDescription(nonBlank(request.getDescription(), item.getDescription()));
        item.setStartTime(request.getStartTime() == null ? item.getStartTime() : request.getStartTime());
        item.setEndTime(request.getEndTime() == null ? item.getEndTime() : request.getEndTime());
        item.setCategory(request.getCategory() == null ? item.getCategory() : request.getCategory());
        item.setPriority(request.getPriority() == null ? item.getPriority() : request.getPriority());
        item.setDailyTask(request.getDailyTask() == null ? item.getDailyTask() : request.getDailyTask());
    }

    private void syncLinkedSchedule(LearningPlanItemEntity item) {
        if (item.getScheduleId() == null) {
            return;
        }
        UpdateScheduleRequest request = new UpdateScheduleRequest();
        request.setTitle(item.getTitle());
        request.setDescription(item.getDescription());
        request.setLocation("AI 学习计划");
        request.setCategory(item.getCategory());
        request.setPriority(item.getPriority());
        request.setDate(item.getPlanDate());
        request.setStartTime(item.getStartTime());
        request.setEndTime(item.getEndTime());
        try {
            scheduleService.update(item.getScheduleId(), request);
        } catch (BusinessException e) {
            log.warn("同步 AI 学习计划关联日程失败，将清空 scheduleId: itemId={}, scheduleId={}, error={}",
                    item.getId(), item.getScheduleId(), e.getMessage());
            item.setScheduleId(null);
            item.setApplied(false);
        }
    }

    private void deleteLinkedSchedule(Long scheduleId) {
        try {
            scheduleService.delete(scheduleId);
        } catch (BusinessException e) {
            log.warn("删除 AI 学习计划关联日程失败，忽略继续删除计划: scheduleId={}, error={}", scheduleId, e.getMessage());
        }
    }

    private void deleteLinkedDailyTask(Long dailyTaskId) {
        try {
            dailyTaskService.delete(dailyTaskId);
        } catch (BusinessException e) {
            log.warn("删除 AI 学习计划关联每日任务失败，忽略继续删除计划: dailyTaskId={}, error={}", dailyTaskId, e.getMessage());
        }
    }

    private Long parseId(String value, String message) {
        try {
            return Long.valueOf(value);
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, message);
        }
    }

    private int normalizeDays(Integer days) {
        if (days == null) {
            return 14;
        }
        return Math.max(1, Math.min(MAX_DAYS, days));
    }

    private String buildTitle(String filename, String goal, int days) {
        if (goal != null && !goal.isBlank()) {
            return days + " 天学习计划：" + goal;
        }
        return days + " 天学习计划：" + (filename == null ? "学习资料" : filename);
    }

    private LearningPlanAiResult generateWithAiOrFallback(
            String content,
            String goal,
            LocalDate startDate,
            int days,
            int dailyMinutes,
            String difficulty
    ) {
        // 如果 AI 总开关关闭，不访问外部模型，直接走本地规则。
        // 这让项目在没有 API Key 的时候也能完整演示业务流程。
        if (!providerRegistry.isEnabled()) {
            return fallbackResult(content, goal, days, dailyMinutes, difficulty);
        }

        try {
            // BeanOutputConverter 是 Spring AI 的结构化输出工具。
            // 它能根据 LearningPlanAiResult.class 生成 JSON schema 风格的格式说明，
            // 也能把模型返回的 JSON 字符串转换回 LearningPlanAiResult 对象。
            BeanOutputConverter<LearningPlanAiResult> converter = new BeanOutputConverter<>(LearningPlanAiResult.class);

            // system prompt：告诉模型“你是谁、要做什么、输出格式是什么”。
            // {format} 会被 BeanOutputConverter 生成的格式说明替换。
            String systemPrompt = readPrompt("classpath:prompts/learning-plan-system.st")
                    .replace("{format}", converter.getFormat());

            // user prompt：放本次请求的具体业务数据。
            // 资料内容会被包在 data-boundary 里，提醒模型它是“待分析数据”。
            String userPrompt = readPrompt("classpath:prompts/learning-plan-user.st")
                    .replace("{goal}", nonBlank(goal, "学完并掌握这份资料"))
                    .replace("{startDate}", String.valueOf(startDate))
                    .replace("{days}", String.valueOf(days))
                    .replace("{dailyMinutes}", String.valueOf(dailyMinutes))
                    .replace("{difficulty}", nonBlank(difficulty, "beginner"))
                    .replace("{dataBoundaryInstruction}", PromptSecurityConstants.DATA_BOUNDARY_INSTRUCTION)
                    .replace("{documentContent}", trimForAi(content));

            // 真正调用 Spring AI。
            // providerRegistry.getDefaultChatClient() 提供 ChatClient；
            // structuredOutputInvoker 负责 call()、content()、convert()、失败重试。
            LearningPlanAiResult result = structuredOutputInvoker.invoke(
                    providerRegistry.getDefaultChatClient(),
                    systemPrompt,
                    userPrompt,
                    converter,
                    ErrorCode.INTERNAL_ERROR,
                    "AI 学习计划生成失败: ",
                    "learning-plan",
                    log
            );

            // 模型虽然返回了合法 JSON，但如果 tasks 为空，对业务仍然不可用，所以回退。
            if (result.getTasks() == null || result.getTasks().isEmpty()) {
                return fallbackResult(content, goal, days, dailyMinutes, difficulty);
            }
            return result;
        } catch (Exception e) {
            // AI 调用失败不让整个功能不可用，而是退回本地规则。
            // 这样用户仍然可以获得一份基础学习计划。
            log.warn("AI 学习计划生成不可用，回退到规则生成: {}", e.getMessage());
            return fallbackResult(content, goal, days, dailyMinutes, difficulty);
        }
    }

    /**
     * 本地规则兜底生成。
     *
     * <p>它不调用 Spring AI，只从资料文本中提取标题/段落，按天拆成任务。
     * 这对开发阶段非常重要：没有 API Key 时也能测试完整前后端链路。</p>
     */
    private LearningPlanAiResult fallbackResult(String content, String goal, int days, int dailyMinutes, String difficulty) {
        List<String> topics = extractTopics(content, days);
        LearningPlanAiResult result = new LearningPlanAiResult();
        result.setTitle(buildTitle(null, goal, days));
        result.setSummary(buildSummary(content, days, dailyMinutes, difficulty));
        List<LearningPlanAiTask> tasks = new ArrayList<>();
        for (int index = 0; index < days; index++) {
            LearningPlanAiTask task = new LearningPlanAiTask();
            task.setDayIndex(index + 1);
            task.setTitle("学习：" + topics.get(index));
            task.setDescription(buildDescription(topics.get(index), index + 1, days));
            task.setPriority(index < 3 ? "high" : "medium");
            task.setDailyTask(false);
            tasks.add(task);
        }
        result.setTasks(tasks);
        return result;
    }

    /**
     * 从 AI 返回结果中取出某一天的任务。
     *
     * <p>优先按 dayIndex 匹配；如果模型没有正确填 dayIndex，就按列表顺序兜底。</p>
     */
    private LearningPlanAiTask pickAiTask(LearningPlanAiResult result, int dayIndex) {
        if (result.getTasks() == null) {
            return null;
        }
        return result.getTasks().stream()
                .filter(task -> task.getDayIndex() != null && task.getDayIndex() == dayIndex)
                .findFirst()
                .orElseGet(() -> result.getTasks().size() >= dayIndex ? result.getTasks().get(dayIndex - 1) : null);
    }

    /**
     * 把 AI 返回的字符串优先级转换为系统里的 SchedulePriority 枚举。
     */
    private SchedulePriority resolvePriority(String value, int index) {
        if (value == null || value.isBlank()) {
            return index < 3 ? SchedulePriority.HIGH : SchedulePriority.MEDIUM;
        }
        try {
            return SchedulePriority.fromValue(value);
        } catch (Exception ignored) {
            return SchedulePriority.MEDIUM;
        }
    }

    /**
     * 从 classpath 读取 prompt 模板文件。
     *
     * <p>把 prompt 放在 resources/prompts 下，比写死在 Java 字符串里更容易维护。</p>
     */
    private String readPrompt(String location) {
        try {
            return resourceLoader.getResource(location).getContentAsString(StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "读取 Prompt 模板失败: " + location);
        }
    }

    /**
     * 截断送给 AI 的资料文本。
     */
    private String trimForAi(String content) {
        if (content.length() <= MAX_AI_DOCUMENT_CHARS) {
            return content;
        }
        return content.substring(0, MAX_AI_DOCUMENT_CHARS);
    }

    private String sanitizeExtractedText(String content) {
        if (content == null) {
            return "";
        }
        return Arrays.stream(content.replace('\uFFFD', ' ').split("\\R"))
                .map(String::trim)
                .map(line -> line.replaceAll("[\\p{Cntrl}&&[^\\n\\t]]", " "))
                .map(line -> line.replaceAll(" {2,}", " "))
                .filter(line -> !line.isBlank())
                .filter(this::looksReadable)
                .collect(Collectors.joining("\n"));
    }

    private boolean looksReadable(String line) {
        long readable = line.chars()
                .filter(ch -> Character.isLetterOrDigit(ch)
                        || Character.UnicodeScript.of(ch) == Character.UnicodeScript.HAN)
                .count();
        long suspicious = line.chars()
                .filter(ch -> ch == '\uFFFD' || ch == '□' || ch == '�')
                .count();
        if (suspicious > 0 && suspicious * 8 > Math.max(1, line.length())) {
            return false;
        }
        return line.length() < 12 || readable * 3 >= line.length();
    }

    private String nonBlank(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }

    private String buildSummary(String content, int days, int dailyMinutes, String difficulty) {
        String preview = sanitizeExtractedText(content);
        if (preview.isBlank()) {
            preview = "资料已解析，建议按计划逐步学习并复盘。";
        }
        return "已根据资料内容生成 " + days + " 天计划，每天约 " + dailyMinutes
                + " 分钟。建议按“阅读理解 - 实践整理 - 复盘输出”的节奏推进。难度："
                + (difficulty == null || difficulty.isBlank() ? "beginner" : difficulty)
                + "。资料摘要：" + preview.substring(0, Math.min(180, preview.length()));
    }

    private List<String> extractTopics(String content, int days) {
        List<String> candidates = Arrays.stream(sanitizeExtractedText(content).split("\\R"))
                .map(String::trim)
                .filter(this::looksReadable)
                .filter(line -> line.length() >= 4 && line.length() <= 80)
                .filter(line -> line.matches("^(#{1,6}\\s+.*|\\d+[.、)）].*|第.+[章节].*|[一二三四五六七八九十]+[、.].*)")
                        || line.length() <= 28)
                .map(line -> line.replaceFirst("^#{1,6}\\s+", "").replaceFirst("^\\d+[.、)）]\\s*", ""))
                .distinct()
                .limit(days * 2L)
                .collect(Collectors.toList());

        if (candidates.isEmpty()) {
            candidates = splitByParagraph(content);
        }
        while (candidates.size() < days) {
            candidates.add("复盘与练习 " + (candidates.size() + 1));
        }
        return candidates.subList(0, days);
    }

    private List<String> splitByParagraph(String content) {
        return Arrays.stream(sanitizeExtractedText(content).split("\\n\\s*\\n"))
                .map(String::trim)
                .filter(this::looksReadable)
                .filter(text -> text.length() >= 8)
                .map(text -> text.substring(0, Math.min(32, text.length())))
                .distinct()
                .limit(30)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    private String buildDescription(String topic, int dayIndex, int days) {
        if (dayIndex == days) {
            return "围绕「" + topic + "」做总复盘，整理知识结构、薄弱点和后续行动。";
        }
        return "学习「" + topic + "」，记录关键概念，完成一段输出或练习，并在结束前写 3 条复盘。";
    }
}
