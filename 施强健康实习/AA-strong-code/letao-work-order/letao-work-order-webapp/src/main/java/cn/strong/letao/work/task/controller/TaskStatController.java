package cn.strong.letao.work.task.controller;

import cn.strong.common.base.Result;
import cn.strong.letao.work.order.core.task.annotation.TaskAuth;
import cn.strong.letao.work.order.model.request.task.HeaderMessage;
import cn.strong.letao.work.order.model.request.task.TaskHandlingStatReq;
import cn.strong.letao.work.order.model.request.task.TaskSummaryStatReq;
import cn.strong.letao.work.order.model.response.task.TaskHandlingStatResp;
import cn.strong.letao.work.order.model.response.task.TaskSummaryStatResp;
import cn.strong.letao.work.task.facade.TaskStatisticsFacade;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author Mars
 * @date 2023/4/24 17:20
 */
@Api(tags = "任务统计API")
@RestController
@RequestMapping("/api/task/stat")
public class TaskStatController {

    @Resource
    private TaskStatisticsFacade taskStatisticsFacade;

    @ApiOperation("任务类型统计")
    @PostMapping("/summary")
    public Result<TaskSummaryStatResp> summaryStat(@Validated @RequestBody TaskSummaryStatReq req,
                                                   @ApiIgnore @TaskAuth HeaderMessage headerMessage) throws Exception {
        return Result.ok(taskStatisticsFacade.summaryStat(req, headerMessage.getTaskAuthInfo()));
    }

    @ApiOperation("任务处理情况")
    @PostMapping("/handling")
    public Result<List<TaskHandlingStatResp>> handlingStat(@Validated @RequestBody TaskHandlingStatReq req,
                                                           @ApiIgnore @TaskAuth HeaderMessage headerMessage) {
        return Result.ok(taskStatisticsFacade.handlingStat(req, headerMessage.getTaskAuthInfo()));
    }

}

