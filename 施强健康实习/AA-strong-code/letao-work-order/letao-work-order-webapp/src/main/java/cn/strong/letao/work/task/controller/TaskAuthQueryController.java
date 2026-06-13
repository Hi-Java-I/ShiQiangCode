package cn.strong.letao.work.task.controller;

import cn.hutool.core.util.BooleanUtil;
import cn.strong.common.base.Page;
import cn.strong.common.base.Result;
import cn.strong.letao.work.order.constants.task.TagTypeEnum;
import cn.strong.letao.work.order.model.request.task.SelectScheduleListReq;
import cn.strong.letao.work.order.model.request.task.SelectSchedulePageReq;
import cn.strong.letao.work.order.model.request.task.SelectTaskPageReq;
import cn.strong.letao.work.order.model.response.task.*;
import cn.strong.letao.work.task.facade.PersonScheduledFacade;
import cn.strong.letao.work.task.facade.TaskQueryFacade;
import cn.strong.model.auth.BaseUserInfo;
import cn.strong.user.auth.parser.annotation.CurrentUser;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * @author szz
 * @date 2023/5/18 10:52
 */
@Api(tags = "任务查询-前端调用")
@RestController
@RefreshScope
@Slf4j
@RequestMapping(value = "/auth/task/query")
public class TaskAuthQueryController {

    @Resource
    private TaskQueryFacade taskQueryFacade;

    @Resource
    private PersonScheduledFacade personScheduledFacade;

    @Value("${letao.work.hasCountCache:false}")
    public Boolean hasCountCache;

    @ApiOperation("获取日程类型列表")
    @PostMapping("/getScheduleTypes")
    public Result<List<ScheduleTypeResp>> getScheduleTypes(@ApiIgnore @CurrentUser BaseUserInfo baseUserInfo) {
        return Result.ok(personScheduledFacade.getScheduleTypes(baseUserInfo));
    }

    @ApiOperation("获取日程统计")
    @PostMapping("/getScheduledStatistics")
    public Result<ScheduleStatisticsResp> getScheduledStatistics(@Validated @RequestBody SelectScheduleListReq selectScheduleListReq,
                                                                 @ApiIgnore @CurrentUser BaseUserInfo baseUserInfo) {
        return Result.ok(taskQueryFacade.getAuthScheduleQueryStaticstics(selectScheduleListReq, baseUserInfo));
    }

    @ApiOperation("获取日程列表")
    @PostMapping("/getScheduledListSort")
    public Result<List<ToDoTaskResp>> getDaySort(@Validated @RequestBody SelectScheduleListReq selectScheduleListReq,
                                                 @ApiIgnore @CurrentUser BaseUserInfo baseUserInfo) {
        List<ToDoTaskResp> authQueryTaskList = taskQueryFacade.getAuthScheduleQueryTaskList(selectScheduleListReq, baseUserInfo);
        return Result.ok(authQueryTaskList);
    }

    @ApiOperation("获取日程列表的日期数据")
    @PostMapping("/getScheduledDateList")
    public Result<ScheduledDateListResp> getScheduledDateList(@Validated @RequestBody SelectScheduleListReq selectScheduleListReq,
                                                              @ApiIgnore @CurrentUser BaseUserInfo baseUserInfo) {
        return Result.ok(taskQueryFacade.getScheduledDateList(selectScheduleListReq, baseUserInfo));
    }

    @ApiOperation("获取日程分页")
    @PostMapping("/getScheduledPageSort")
    public Result<Page<ToDoTaskResp>> getDayPageSort(@Validated @RequestBody SelectSchedulePageReq selectSchedulePageReq,
                                                     @ApiIgnore @CurrentUser BaseUserInfo baseUserInfo) {
        Page<ToDoTaskResp> authQueryTaskList = taskQueryFacade.getAuthScheduleQueryTaskPage(selectSchedulePageReq, baseUserInfo);
        return Result.ok(authQueryTaskList);
    }

    @ApiOperation("获取日程详情")
    @GetMapping("/getScheduleInfo")
    public Result<PersonScheduleResp> getScheduleInfo(Long taskId, @ApiIgnore @CurrentUser BaseUserInfo baseUserInfo) {
        return Result.ok(taskQueryFacade.getScheduleInfo(taskId, baseUserInfo));
    }

    @ApiOperation("获取日程详情V1")
    @GetMapping("/getScheduleInfoV1")
    public Result<PersonScheduleResp> getScheduleInfoV1(Long taskId, @ApiIgnore @CurrentUser BaseUserInfo baseUserInfo) {
        return Result.ok(taskQueryFacade.getScheduleInfoV1(taskId, baseUserInfo));
    }

    @ApiOperation("获取任务分页信息")
    @PostMapping("/getTaskListPage")
    public Result<Page<ToDoTaskResp>> getTaskListPage(@RequestBody SelectTaskPageReq selectTaskPageReq,
                                                      @ApiIgnore @CurrentUser BaseUserInfo baseUserInfo) {
        Page<ToDoTaskResp> authTaskPage = taskQueryFacade.getAuthTaskPage(selectTaskPageReq, baseUserInfo);
        return Result.ok(authTaskPage);
    }
    @ApiOperation("获取个人未处理待办数量")
    @GetMapping("/getToDoCount")
    @ApiImplicitParam(name = "systemId", value = "系统id (19为BD工作台)", required = false, dataType = "Integer")
    public Result<Long> getToDoCount(@RequestParam(value = "systemId", required = false) Integer systemId,
            @ApiIgnore @CurrentUser BaseUserInfo baseUserInfo) {
        if (hasQueryCache(systemId)) {
            log.info("getToDoCount hasQueryCache");
            return Result.ok(taskQueryFacade.queryUnprocessedNum(baseUserInfo.getUserId(), TagTypeEnum.TODO.getCode()));
        }

        return Result.ok(taskQueryFacade.getUnDoCount(baseUserInfo, systemId));
    }

    private boolean hasQueryCache(Integer systemId) {
        if (Objects.nonNull(systemId)) {
            return false;
        }
        return BooleanUtil.isTrue(hasCountCache);
    }

    @ApiOperation("获取个人待处理日程数量")
    @GetMapping("/getScheduleCount")
    @ApiImplicitParam(name = "systemId", value = "系统id (19为BD工作台)", required = false, dataType = "Integer")
    public Result<Integer> getScheduleCount(@RequestParam(value = "systemId", required = false) Integer systemId,
            @ApiIgnore @CurrentUser BaseUserInfo baseUserInfo) {
        if (hasQueryCache(systemId)) {
            log.info("getScheduleCount hasQueryCache");
            Long scheduleCount = taskQueryFacade.queryUnprocessedNum(baseUserInfo.getUserId(), TagTypeEnum.SCHEDULE.getCode());
            return Result.ok(Integer.valueOf(scheduleCount + ""));
        }
        return Result.ok(taskQueryFacade.getScheduleCount(baseUserInfo, systemId));
    }

}