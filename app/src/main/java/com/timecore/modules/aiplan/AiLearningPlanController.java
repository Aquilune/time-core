package com.timecore.modules.aiplan;

import com.timecore.common.result.Result;
import com.timecore.modules.aiplan.model.LearningPlanApplyRequest;
import com.timecore.modules.aiplan.model.LearningPlanDTO;
import com.timecore.modules.aiplan.model.LearningPlanUpdateRequest;
import com.timecore.modules.aiplan.service.LearningPlanApplyService;
import com.timecore.modules.aiplan.service.LearningPlanGenerateService;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * AI 学习计划接口层。
 *
 * <p>Controller 只负责接收 HTTP 请求、解析参数、调用 Service、返回统一 Result。
 * 具体的文件解析、AI 调用、计划保存都放在 Service 中。</p>
 */
@RestController
@RequestMapping("/api/ai-plans")
public class AiLearningPlanController {

    /**
     * 负责生成/查询学习计划。
     */
    private final LearningPlanGenerateService generateService;

    /**
     * 负责把学习计划应用到日程和每日任务。
     */
    private final LearningPlanApplyService applyService;

    public AiLearningPlanController(LearningPlanGenerateService generateService, LearningPlanApplyService applyService) {
        this.generateService = generateService;
        this.applyService = applyService;
    }

    /**
     * 上传学习资料并生成学习计划。
     *
     * <p>consumes = multipart/form-data 表示这个接口接收文件上传。
     * 前端需要用 FormData 传 file、goal、days 等字段。</p>
     */
    @PostMapping(value = "/generate", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<LearningPlanDTO> generate(
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) String goal,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) Integer days,
            @RequestParam(required = false) Integer dailyMinutes,
            @RequestParam(required = false) String difficulty
    ) {
        return Result.success(generateService.generate(file, goal, startDate, days, dailyMinutes, difficulty));
    }

    /**
     * 查看历史生成过的学习计划。
     */
    @GetMapping
    public Result<List<LearningPlanDTO>> list() {
        return Result.success(generateService.list());
    }

    /**
     * 查看某个学习计划详情。
     */
    @GetMapping("/{id}")
    public Result<LearningPlanDTO> getById(@PathVariable Long id) {
        return Result.success(generateService.getById(id));
    }

    @PutMapping("/{id}")
    public Result<LearningPlanDTO> update(@PathVariable Long id, @RequestBody LearningPlanUpdateRequest request) {
        return Result.success(generateService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        generateService.delete(id);
        return Result.success();
    }

    /**
     * 一键应用学习计划。
     *
     * <p>应用后会把学习计划明细转换成 schedule 表里的真实日程；
     * 如果用户选择同步每日任务，也会写入每日任务模块。</p>
     */
    @PostMapping("/{id}/apply")
    public Result<LearningPlanDTO> apply(@PathVariable Long id, @RequestBody(required = false) LearningPlanApplyRequest request) {
        return Result.success(applyService.apply(id, request));
    }
}
