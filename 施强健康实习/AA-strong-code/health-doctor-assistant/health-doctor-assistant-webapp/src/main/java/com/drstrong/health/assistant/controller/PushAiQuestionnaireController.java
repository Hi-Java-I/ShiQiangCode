package com.drstrong.health.assistant.controller;

import com.drstrong.health.assistant.model.request.PushAIToolToDoRequest;
import com.drstrong.health.assistant.service.IAiQuestionnaireService;
import com.drstrong.health.common.model.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;


/**
 * <p>
 * 医生评价相关
 * </p>
 *
 * @author zzw
 * @since 2023-10-20
 */
@RestController
@RequestMapping("/push/ai/questionnaire")
@Api(tags = "批量推送待办")
public class PushAiQuestionnaireController {

    @Resource
    private IAiQuestionnaireService aiQuestionnaireService;

    @PostMapping("/batchPush")
    @ApiOperation(value = "添加评价")
    public Result<Void> batchPushAiQuestionnaire(@RequestBody List<String> erpIds) {
        aiQuestionnaireService.batchPushAiQuestionnaire(erpIds);
        return Result.success();
    }

    @PostMapping("/batchPush/v2")
    @ApiOperation(value = "推送ai待办")
    public Result<Void> batchPushAiQuestionnaireV2(@RequestBody PushAIToolToDoRequest request) {
        aiQuestionnaireService.batchPushAiQuestionnaireV2(request);
        return Result.success();
    }

    @PostMapping("/complete")
    @ApiOperation(value = "完成待办")
    public Result<Void> completeToDo(@RequestParam("tempWorkOrderId") String tempWorkOrderId) {
        aiQuestionnaireService.completeToDo(tempWorkOrderId);
        return Result.success();
    }

}
