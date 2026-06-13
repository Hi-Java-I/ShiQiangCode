package cn.strong.letao.work.task.controller;

import cn.strong.common.base.Result;
import cn.strong.letao.work.task.facade.LekeScheduleFacade;
import cn.strong.letao.work.order.model.request.task.GetScheduleListReq;
import cn.strong.letao.work.order.model.response.ScheduleListResp;
import cn.strong.letao.work.order.model.response.task.ScheduledDateListResp;
import cn.strong.letao.work.order.model.response.task.ToDoTaskResp;
import io.swagger.annotations.ApiOperation;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.constraints.NotNull;

/**
 * @Classname LekeScheduleController
 * @Description 乐课网的日程
 * @Date 2025/7/25 14:54
 * @Created by Liangjie
 */
@RestController
@RequestMapping("/unauth")
public class LekeScheduleController {

    @Resource
    private LekeScheduleFacade lekeScheduleFacade;


    @ApiOperation("获取日程列表的日期数据---日历上的小红点")
    @PostMapping("/getScheduledIsExist")
    public Result<ScheduledDateListResp> getScheduledIsExist(@Validated @RequestBody GetScheduleListReq req) {
        return Result.ok(lekeScheduleFacade.getScheduledIsExist(req));
    }


    @ApiOperation("获取日程列表")
    @PostMapping("/getScheduleList")
    public Result<ScheduleListResp> getScheduleList(@Validated @RequestBody GetScheduleListReq req) {
        return Result.ok(lekeScheduleFacade.getAllScheduleList(req));
    }

    @ApiOperation("获取日程详情")
    @GetMapping("/getSchedule/{id}/{roleId}")
    public Result<ToDoTaskResp> getSchedule(@PathVariable @NotNull(message = "id不能为空") Long id,
                                            @PathVariable @NotNull(message = "角色id不能为空") Long roleId) {
        return Result.ok(lekeScheduleFacade.getToDoTask(id, roleId));
    }
}
