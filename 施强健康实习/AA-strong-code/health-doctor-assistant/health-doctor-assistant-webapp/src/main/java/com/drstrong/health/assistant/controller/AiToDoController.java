package com.drstrong.health.assistant.controller;

import com.drstrong.health.assistant.model.request.PushAIToolToDoRequest;
import com.drstrong.health.assistant.service.IAiToDoService;
import com.drstrong.health.common.model.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;


/**
 * <p>
 * AI待办Controller
 * </p>
 *
 * @author zzw
 * @since 2025-07-01
 */
@RestController
@RequestMapping("/ai/toDo")
@Api(tags = "AI待办")
public class AiToDoController {

    @Resource
    private IAiToDoService aiToDoService;

    @PostMapping("/chatTool/batchPush")
    @ApiOperation(value = "发送AI工具待办")
    public Result<Void> batchPushAiChatTool(@RequestBody List<String> erpIds) {
        aiToDoService.batchPushAiChatToolTodo(erpIds);
        return Result.success();
    }


    @PostMapping("/chatTool/complete")
    @ApiOperation(value = "完成AI工具待办")
    public Result<Void> completeChatToolToDo(@RequestParam("tempBusinessId") String tempBusinessId) {
        aiToDoService.completeAiChatToolToDo(tempBusinessId);
        return Result.success();
    }

}
