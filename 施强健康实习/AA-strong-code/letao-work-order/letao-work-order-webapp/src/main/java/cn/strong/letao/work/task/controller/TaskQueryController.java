package cn.strong.letao.work.task.controller;

import cn.strong.common.base.Page;
import cn.strong.common.base.Result;
import cn.strong.letao.work.order.core.task.annotation.TaskAuth;
import cn.strong.letao.work.order.model.dto.TaskAndParticipantDTO;
import cn.strong.letao.work.order.model.request.task.*;
import cn.strong.letao.work.order.model.response.task.*;
import cn.strong.letao.work.task.facade.TaskQueryFacade;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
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
@Api(tags = "任务查询API")
@RestController
@RequestMapping("/api/task/query")
public class TaskQueryController {

    @Resource
    private TaskQueryFacade taskQueryFacade;

    @ApiOperation("分页查询任务")
    @PostMapping("/page")
    public Result<Page<SelectTaskResp>> queryTaskPage(@Validated @RequestBody SelectTaskPageReq queryReq,
                                                      @ApiIgnore @TaskAuth HeaderMessage headerMessage) {
        return Result.ok(taskQueryFacade.queryTaskPage(queryReq, headerMessage.getTaskAuthInfo()));
    }

    @ApiOperation("列表查询任务")
    @PostMapping("/list")
    public Result<List<SelectTaskResp>> queryTaskList(@Validated @RequestBody SelectTaskListReq queryReq,
                                                      @ApiIgnore @TaskAuth HeaderMessage headerMessage) {
        return Result.ok(taskQueryFacade.queryTaskList(queryReq, headerMessage.getTaskAuthInfo()));
    }

    @ApiOperation("列表查询任务ID列表")
    @PostMapping("/queryTaskIds")
    public Result<List<Long>> queryTaskIds(@Validated @RequestBody SelectTaskListReq queryReq,
                                                      @ApiIgnore @TaskAuth HeaderMessage headerMessage) {
        return Result.ok(taskQueryFacade.queryTaskIds(queryReq, headerMessage.getTaskAuthInfo()));
    }

    @ApiOperation("查询任务参与者ID列表")
    @GetMapping("/participantIds")
    public Result<List<Long>> queryTaskParticipantIds(@Validated SelectTaskParticipantReq queryReq,
                                                      @ApiIgnore @TaskAuth HeaderMessage headerMessage) {
        return Result.ok(taskQueryFacade.queryTaskParticipantIds(queryReq, headerMessage.getTaskAuthInfo()));
    }

    @ApiOperation("分页查询任务处理过程")
    @PostMapping("/processPage")
    public Result<Page<SelectTaskProcessResp>> queryTaskProcessPage(@Validated @RequestBody SelectTaskProcessPageReq queryReq,
                                                                    @ApiIgnore @TaskAuth HeaderMessage headerMessage) {
        return Result.ok(taskQueryFacade.queryTaskProcessPage(queryReq, headerMessage.getTaskAuthInfo()));
    }

    @ApiOperation("列表查询任务处理过程")
    @PostMapping("/processList")
    public Result<List<SelectTaskProcessResp>> queryTaskProcessList(@Validated @RequestBody SelectTaskProcessListReq queryReq,
                                                                    @ApiIgnore @TaskAuth HeaderMessage headerMessage) {
        return Result.ok(taskQueryFacade.queryTaskProcessList(queryReq, headerMessage.getTaskAuthInfo()));
    }

    @ApiOperation("查询各任务的最新处理过程列表")
    @PostMapping("/latestProcessList")
    public Result<List<SelectTaskProcessResp>> queryLatestTaskProcessList(@Validated @RequestBody SelectLatestTaskProcessListReq queryReq,
                                                                    @ApiIgnore @TaskAuth HeaderMessage headerMessage) {
        return Result.ok(taskQueryFacade.queryLatestTaskProcessList(queryReq, headerMessage.getTaskAuthInfo()));
    }

    @ApiOperation("根据流程id查询任务处理过程")
    @ApiImplicitParam(name = "id", value = "流程id", required = true, dataTypeClass = Long.class)
    @GetMapping("/queryProcessById")
    public Result<SelectTaskProcessResp> queryProcessById(@RequestParam("id") Long id,
                                                          @ApiIgnore @TaskAuth HeaderMessage headerMessage) {
        return Result.ok(taskQueryFacade.queryProcessById(id, headerMessage.getTaskAuthInfo()));
    }

    @ApiOperation("分页查询任务和相关负责人")
    @PostMapping("/taskAndParticipantPage")
    public Result<Page<TaskAndParticipantDTO>> queryTaskAndParticipantPage(@Validated @RequestBody QueryTaskAndParticipantReq queryReq,
                                                                           @ApiIgnore @TaskAuth HeaderMessage headerMessage) {
        return Result.ok(taskQueryFacade.queryTaskAndParticipantPage(queryReq, headerMessage.getTaskAuthInfo()));
    }

    @ApiOperation("列表查询任务和相关负责人")
    @PostMapping("/taskAndParticipantList")
    public Result<List<TaskAndParticipantDTO>> taskAndParticipantList(@Validated @RequestBody QueryTaskAndParticipantReq queryReq,
                                                                           @ApiIgnore @TaskAuth HeaderMessage headerMessage) {
        return Result.ok(taskQueryFacade.taskAndParticipantList(queryReq, headerMessage.getTaskAuthInfo()));
    }

    @ApiOperation("通过执行人或负责人获取父任务ID列表")
    @GetMapping("/getParentIdsByBelongUserIdOrChargeUserId")
    public Result<List<Long>> getParentIdsByBelongUserIdOrChargeUserId(@ApiIgnore @TaskAuth HeaderMessage headerMessage) {
        return Result.ok(taskQueryFacade.getParentIdsByBelongUserIdOrChargeUserId(headerMessage.getTaskAuthInfo()));
    }

    @ApiOperation("分页查询参与的父任务")
    @PostMapping("/participateParentPage")
    public Result<Page<TaskAndParticipantDTO>> queryParticipateParentPage(@Validated @RequestBody QueryTaskAndParticipantReq queryReq,
                                                                          @RequestParam(value = "ids", required = false) List<Long> ids,
                                                                          @ApiIgnore @TaskAuth HeaderMessage headerMessage) {
        return Result.ok(taskQueryFacade.queryParticipateParentPage(queryReq, ids, headerMessage.getTaskAuthInfo()));
    }

    @ApiOperation("根据任务ID列表获取任务列表数据")
    @GetMapping("/queryTaskListByIds")
    public Result<List<SelectTaskResp>> queryTaskListByIds(@Validated @RequestParam(value = "taskIds") List<Long> taskIds,
                                                      @ApiIgnore @TaskAuth HeaderMessage headerMessage) {
        return Result.ok(taskQueryFacade.queryTaskListByIds(taskIds, headerMessage.getTaskAuthInfo()));
    }

    @ApiOperation("根据任务ID获取任务数据")
    @ApiImplicitParam(name = "taskId", value = "任务id", required = true, dataTypeClass = Long.class)
    @GetMapping("/queryTaskById")
    public Result<SelectTaskResp> queryTaskById(@RequestParam("taskId") Long taskId,
                                                      @ApiIgnore @TaskAuth HeaderMessage headerMessage) {
        return Result.ok(taskQueryFacade.queryTaskById(taskId, headerMessage.getTaskAuthInfo()));
    }

    @ApiOperation("根据任务ID获取任务数据,不校验")
    @ApiImplicitParam(name = "taskId", value = "任务id", required = true, dataTypeClass = Long.class)
    @GetMapping("/queryTaskByIdWithOutAuth")
    public Result<SelectTaskResp> queryTaskByIdWithOutAuth(@RequestParam("taskId") Long taskId) {
        return Result.ok(taskQueryFacade.queryTaskByIdWithOutAuth(taskId));
    }

    @ApiOperation("根据任务ID列表获取任务完成进度")
    @PostMapping("/queryTaskCompleteProgress")
    public Result<List<TaskCompleteProgressResp>> queryTaskCompleteProgress(@Validated @RequestBody TaskIdListReq taskIdListReq,
                                                                                        @ApiIgnore @TaskAuth HeaderMessage headerMessage) {
        return Result.ok(taskQueryFacade.queryTaskCompleteProgress(taskIdListReq.getTaskIds(), headerMessage.getTaskAuthInfo()));
    }

    @ApiOperation("行事历定制查询：根据任务ID列表获取任务参与人数")
    @GetMapping("/queryTaskParticipantNumForCalendar")
    public Result<List<TaskParticipantNumResp>> queryTaskParticipantNumForCalendar(@Validated @RequestParam("taskIds") List<Long> taskIds,
                                                                        @ApiIgnore @TaskAuth HeaderMessage headerMessage) {
        return Result.ok(taskQueryFacade.queryTaskParticipantNumForCalendar(taskIds, headerMessage.getTaskAuthInfo()));
    }

    @ApiOperation("条件查询任务关联列表")
    @PostMapping("/queryTaskRelationList")
    public Result<List<TaskRelationResp>> queryTaskRelationList(@Validated @RequestBody SelectTaskRelationReq queryReq,
                                                                @ApiIgnore @TaskAuth HeaderMessage headerMessage) {
        return Result.ok(taskQueryFacade.queryTaskRelationList(queryReq, headerMessage.getTaskAuthInfo()));
    }

    @ApiOperation("分页查询我创建或在ID列表中的")
    @PostMapping("/queryTaskListByCreatedByOrIds")
    public Result<Page<SelectTaskResp>> queryTaskListByCreatedByOrIds(@Validated @RequestBody SelectTaskPageReq queryReq,
                                                                          @ApiIgnore @TaskAuth HeaderMessage headerMessage) {
        return Result.ok(taskQueryFacade.queryTaskListByCreatedByOrIds(queryReq, queryReq.getOrTaskIds(), headerMessage.getTaskAuthInfo()));
    }

    @ApiOperation("根据任务id获取子任务列表")
    @ApiImplicitParam(name = "taskId", value = "任务id", required = true, dataTypeClass = Long.class)
    @PostMapping("/queryChildren")
    public Result<List<SelectTaskResp>> queryChildren(@RequestParam("taskId") Long taskId,
                                                      @ApiIgnore @TaskAuth HeaderMessage headerMessage) {
        return Result.ok(taskQueryFacade.queryChildren(taskId, headerMessage.getTaskAuthInfo()));
    }

}

