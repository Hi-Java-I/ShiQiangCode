package cn.strong.letao.work.task.controller;

import cn.strong.common.base.Result;
import cn.strong.letao.work.order.constants.task.TaskEventEnum;
import cn.strong.letao.work.order.core.engine.context.TaskEventContext;
import cn.strong.letao.work.order.core.engine.domain.TaskBaseAO;
import cn.strong.letao.work.order.core.task.annotation.TaskAuth;
import cn.strong.letao.work.order.model.request.task.*;
import cn.strong.letao.work.order.model.response.task.TaskCreateResp;
import cn.strong.letao.work.task.facade.TaskFacade;
import cn.strong.letao.work.task.pojo.TaskCommonAO;
import cn.strong.letao.work.task.pojo.TaskCreateAO;
import cn.strong.letao.work.task.pojo.TaskServiceConfigPO;
import cn.strong.letao.work.task.pojo.TaskUpdateAO;
import cn.strong.letao.work.task.service.ITaskServiceConfigService;
import cn.strong.letao.work.task.utils.BeanValidator;
import com.google.common.collect.Lists;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author Mars
 * @date 2023/4/2 11:03
 */
@Api(tags = "任务事件处理")
@RestController
@Slf4j
@RequestMapping("/api/task")
public class TaskController {
    @Resource
    private TaskFacade taskFacade;

    @ApiOperation("同步状态回调")
    @PostMapping("/syncStateCallback")
    public Result<Boolean> syncStateCallback(@Validated @RequestBody SyncStateCallbackReq syncStateCallbackReq) {
        return Result.ok(taskFacade.syncStateCallback(syncStateCallbackReq));
    }

    @ApiOperation("同步健康状态回调")
    @PostMapping("/syncHealthStateCallback")
    public Result<Boolean> syncHealthStateCallback(@Validated @RequestBody SyncStateCallbackReq syncStateCallbackReq) {
        return Result.ok(taskFacade.syncHealthStateCallback(syncStateCallbackReq));
    }

    /**
     * 临时写法
     * @param taskCreateEventReqList
     * @param headerMessage
     * @return
     */
    @ApiOperation("批量创建任务")
    @PostMapping("/multiCreate")
    public Result<Boolean> multiCreate(@RequestBody List<TaskCreateEventReq> taskCreateEventReqList, @ApiIgnore @TaskAuth HeaderMessage headerMessage) {
        BeanValidator.checkList(taskCreateEventReqList);
        taskCreateEventReqList.forEach(taskCreateEventReq -> {
            TaskBaseAO<TaskCreateEventReq, Long> taskBaseAO = new TaskCreateAO(taskCreateEventReq, headerMessage);
            TaskEventContext.<TaskCreateEventReq, Long>getTaskProcessor(TaskEventEnum.CREATE).doProcess(taskBaseAO);
        });
        return Result.ok(Boolean.TRUE);
    }

    @ApiOperation("批量创建任务并返回任务id列表")
    @PostMapping("/multiAdd")
    public Result<List<TaskCreateResp>> multiAdd(@RequestBody List<TaskCreateEventReq> taskCreateEventReqList, @ApiIgnore @TaskAuth HeaderMessage headerMessage) {
        BeanValidator.checkList(taskCreateEventReqList);
        List<TaskCreateResp> resultList = Lists.newArrayList();
        taskCreateEventReqList.forEach(taskCreateEventReq -> {
            TaskBaseAO<TaskCreateEventReq, Long> taskBaseAO = new TaskCreateAO(taskCreateEventReq, headerMessage);
            try {
                Long taskId = TaskEventContext.<TaskCreateEventReq, Long>getTaskProcessor(TaskEventEnum.CREATE).doProcess(taskBaseAO);
                String bizId = taskCreateEventReq.getBizId();
                if (StringUtils.isNotBlank(bizId)) {
                    TaskCreateResp taskCreateResp = new TaskCreateResp();
                    taskCreateResp.setBizId(bizId);
                    taskCreateResp.setTaskId(taskId);
                    resultList.add(taskCreateResp);
                }
            } catch (Exception e) {
                log.error("multiAdd出现异常, msg={}", e.getMessage(), e);
            }
        });
        return Result.ok(resultList);
    }

    @ApiOperation("创建任务")
    @PostMapping("/create")
    public Result<Long> create(@Validated @RequestBody TaskCreateEventReq taskCreateEventReq, @ApiIgnore @TaskAuth HeaderMessage headerMessage) {
        TaskBaseAO<TaskCreateEventReq, Long> taskBaseAO = new TaskCreateAO(taskCreateEventReq, headerMessage);
        Long result = TaskEventContext.<TaskCreateEventReq, Long>getTaskProcessor(TaskEventEnum.CREATE).doProcess(taskBaseAO);
        return Result.ok(result);
    }

    @ApiOperation("修改任务")
    @PostMapping("/update")
    public Result<Boolean> update(@Validated @RequestBody TaskUpdateEventReq taskUpdateEventReq, @ApiIgnore @TaskAuth HeaderMessage headerMessage) {
        TaskBaseAO<TaskUpdateEventReq, Boolean> taskBaseAO = new TaskUpdateAO(taskUpdateEventReq, headerMessage);
        Boolean result = TaskEventContext.<TaskUpdateEventReq, Boolean>getTaskProcessor(TaskEventEnum.UPDATE).doProcess(taskBaseAO);
        return Result.ok(result);
    }

    @ApiOperation("批量修改任务")
    @PostMapping("/multiUpdate")
    public Result<Boolean> multiUpdate(@RequestBody List<TaskUpdateEventReq> taskUpdateEventReqList, @ApiIgnore @TaskAuth HeaderMessage headerMessage) {
        BeanValidator.checkList(taskUpdateEventReqList);
        TaskEventEnum taskEventEnum = TaskEventEnum.UPDATE;

        taskUpdateEventReqList.forEach(taskUpdateEventReq -> {
            TaskBaseAO<TaskUpdateEventReq, Boolean> taskBaseAO = new TaskUpdateAO(taskUpdateEventReq, headerMessage);
            TaskEventContext.<TaskUpdateEventReq, Boolean>getTaskProcessor(taskEventEnum).doProcess(taskBaseAO);
        });
        return Result.ok(Boolean.TRUE);
    }

    @ApiOperation("认领任务")
    @PostMapping("/claim")
    public Result<Boolean> claim(@Validated @RequestBody TaskClaimEventReq taskClaimEventReq, @ApiIgnore @TaskAuth HeaderMessage headerMessage) {
        TaskEventEnum taskEventEnum = TaskEventEnum.CLAIM;
        TaskBaseAO<TaskClaimEventReq, Boolean> taskBaseAO = new TaskCommonAO<>(taskClaimEventReq, headerMessage, taskEventEnum);
        Boolean result = TaskEventContext.<TaskClaimEventReq, Boolean>getTaskProcessor(taskEventEnum).doProcess(taskBaseAO);
        return Result.ok(result);
    }

    @ApiOperation("处理任务")
    @PostMapping("/deal")
    public Result<Boolean> deal(@Validated @RequestBody TaskDealEventReq taskDealEventReq, @ApiIgnore @TaskAuth HeaderMessage headerMessage) {
        TaskEventEnum taskEventEnum = TaskEventEnum.DEAL;
        TaskBaseAO<TaskDealEventReq, Boolean> taskBaseAO = new TaskCommonAO<>(taskDealEventReq, headerMessage, taskEventEnum);
        Boolean result = TaskEventContext.<TaskDealEventReq, Boolean>getTaskProcessor(taskEventEnum).doProcess(taskBaseAO);
        return Result.ok(result);
    }

    @ApiOperation("完成任务")
    @PostMapping("/complete")
    public Result<Boolean> complete(@Validated @RequestBody TaskCompleteEventReq taskCompleteEventReq, @ApiIgnore @TaskAuth HeaderMessage headerMessage) {
        TaskEventEnum taskEventEnum = TaskEventEnum.COMPLETE;
        TaskBaseAO<TaskCompleteEventReq, Boolean> taskBaseAO = new TaskCommonAO<>(taskCompleteEventReq, headerMessage, taskEventEnum);
        Boolean result = TaskEventContext.<TaskCompleteEventReq, Boolean>getTaskProcessor(taskEventEnum).doProcess(taskBaseAO);
        return Result.ok(result);
    }

    @ApiOperation("批量完成任务")
    @PostMapping("/multiComplete")
    public Result<Boolean> multiComplete(@RequestBody List<TaskCompleteEventReq> taskCompleteEventReqList, @ApiIgnore @TaskAuth HeaderMessage headerMessage) {
        BeanValidator.checkList(taskCompleteEventReqList);
        TaskEventEnum taskEventEnum = TaskEventEnum.COMPLETE;

        taskCompleteEventReqList.forEach(taskCompleteEventReq -> {
            TaskBaseAO<TaskCompleteEventReq, Boolean> taskBaseAO = new TaskCommonAO<>(taskCompleteEventReq, headerMessage, taskEventEnum);
            TaskEventContext.<TaskCompleteEventReq, Boolean>getTaskProcessor(taskEventEnum).doProcess(taskBaseAO);
        });
        return Result.ok(Boolean.TRUE);
    }

    @ApiOperation("拒绝任务")
    @PostMapping("/deny")
    public Result<Boolean> deny(@Validated @RequestBody TaskDenyEventReq taskDenyEventReq, @ApiIgnore @TaskAuth HeaderMessage headerMessage) {
        TaskEventEnum taskEventEnum = TaskEventEnum.DENY;
        TaskBaseAO<TaskDenyEventReq, Boolean> taskBaseAO = new TaskCommonAO<>(taskDenyEventReq, headerMessage, taskEventEnum);
        Boolean result = TaskEventContext.<TaskDenyEventReq, Boolean>getTaskProcessor(taskEventEnum).doProcess(taskBaseAO);
        return Result.ok(result);
    }

    @ApiOperation("转派任务")
    @PostMapping("/transfer")
    public Result<Boolean> transfer(@Validated @RequestBody TaskTransferEventReq taskTransferEventReq, @ApiIgnore @TaskAuth HeaderMessage headerMessage) {
        TaskEventEnum taskEventEnum = TaskEventEnum.TRANSFER;
        TaskBaseAO<TaskTransferEventReq, Boolean> taskBaseAO = new TaskCommonAO<>(taskTransferEventReq, headerMessage, taskEventEnum);
        Boolean result = TaskEventContext.<TaskTransferEventReq, Boolean>getTaskProcessor(taskEventEnum).doProcess(taskBaseAO);
        return Result.ok(result);
    }

    @ApiOperation("失效任务")
    @PostMapping("/invalid")
    public Result<Boolean> invalid(@Validated @RequestBody TaskInvalidEventReq taskInvalidEventReq, @ApiIgnore @TaskAuth HeaderMessage headerMessage) {
        TaskEventEnum taskEventEnum = TaskEventEnum.INVALID;
        TaskBaseAO<TaskInvalidEventReq, Boolean> taskBaseAO = new TaskCommonAO<>(taskInvalidEventReq, headerMessage, taskEventEnum);
        Boolean result = TaskEventContext.<TaskInvalidEventReq, Boolean>getTaskProcessor(taskEventEnum).doProcess(taskBaseAO);
        return Result.ok(result);
    }

    @ApiOperation("批量失效任务")
    @PostMapping("/multiInvalid")
    public Result<Boolean> multiInvalid(@RequestBody List<TaskInvalidEventReq> taskInvalidEventReqList, @ApiIgnore @TaskAuth HeaderMessage headerMessage) {
        BeanValidator.checkList(taskInvalidEventReqList);
        TaskEventEnum taskEventEnum = TaskEventEnum.INVALID;
        taskInvalidEventReqList.forEach(taskInvalidEventReq -> {
            TaskBaseAO<TaskInvalidEventReq, Boolean> taskBaseAO = new TaskCommonAO<>(taskInvalidEventReq, headerMessage, taskEventEnum);
            TaskEventContext.<TaskInvalidEventReq, Boolean>getTaskProcessor(taskEventEnum).doProcess(taskBaseAO);
        });
        return Result.ok(Boolean.TRUE);
    }

    @ApiOperation("撤回任务")
    @PostMapping("/revoke")
    public Result<Boolean> revoke(@Validated @RequestBody TaskRevokeEventReq taskRevokeEventReq, @ApiIgnore @TaskAuth HeaderMessage headerMessage) {
        TaskEventEnum taskEventEnum = TaskEventEnum.REVOKE;
        TaskBaseAO<TaskRevokeEventReq, Boolean> taskBaseAO = new TaskCommonAO<>(taskRevokeEventReq, headerMessage, taskEventEnum);
        Boolean result = TaskEventContext.<TaskRevokeEventReq, Boolean>getTaskProcessor(taskEventEnum).doProcess(taskBaseAO);
        return Result.ok(result);
    }

    @ApiOperation("批量撤回任务")
    @PostMapping("/multiRevoke")
    public Result<Boolean> multiRevoke(@RequestBody List<TaskRevokeEventReq> taskRevokeEventReqList, @ApiIgnore @TaskAuth HeaderMessage headerMessage) {
        BeanValidator.checkList(taskRevokeEventReqList);
        TaskEventEnum taskEventEnum = TaskEventEnum.REVOKE;
        taskRevokeEventReqList.forEach(taskRevokeEventReq -> {
            TaskBaseAO<TaskRevokeEventReq, Boolean> taskBaseAO = new TaskCommonAO<>(taskRevokeEventReq, headerMessage, taskEventEnum);
            TaskEventContext.<TaskRevokeEventReq, Boolean>getTaskProcessor(taskEventEnum).doProcess(taskBaseAO);
        });
        return Result.ok(Boolean.TRUE);
    }

    @ApiOperation("删除任务")
    @PostMapping("/delete")
    public Result<Boolean> delete(@Validated @RequestBody TaskDeleteEventReq taskDeleteEventReq, @ApiIgnore @TaskAuth HeaderMessage headerMessage) {
        TaskEventEnum taskEventEnum = TaskEventEnum.DELETE;
        TaskBaseAO<TaskDeleteEventReq, Boolean> taskBaseAO = new TaskCommonAO<>(taskDeleteEventReq, headerMessage, taskEventEnum);
        Boolean result = TaskEventContext.<TaskDeleteEventReq, Boolean>getTaskProcessor(taskEventEnum).doProcess(taskBaseAO);
        return Result.ok(result);
    }

    @ApiOperation("批量删除任务")
    @PostMapping("/multiDelete")
    public Result<Void> multiDelete(@RequestBody List<TaskDeleteEventReq> taskDeleteEventReqList, @ApiIgnore @TaskAuth HeaderMessage headerMessage) {
        BeanValidator.checkList(taskDeleteEventReqList);
        TaskEventEnum taskEventEnum = TaskEventEnum.DELETE;
        taskDeleteEventReqList.forEach(taskDeleteEventReq -> {
            TaskBaseAO<TaskDeleteEventReq, Boolean> taskBaseAO = new TaskCommonAO<>(taskDeleteEventReq, headerMessage, taskEventEnum);
            TaskEventContext.<TaskDeleteEventReq, Boolean>getTaskProcessor(taskEventEnum).doProcess(taskBaseAO);
        });
        return Result.ok();
    }

    @ApiOperation("添加任务处理过程")
    @PostMapping("/addProcess")
    public Result<Boolean> addProcess(@Validated @RequestBody TaskAddProcessEventReq taskAddProcessEventReq, @ApiIgnore @TaskAuth HeaderMessage headerMessage) {
        TaskBaseAO<TaskAddProcessEventReq, Boolean> taskBaseAO = new TaskCommonAO<>(taskAddProcessEventReq, headerMessage,TaskEventEnum.ADD_PROCESS);
        Boolean result = TaskEventContext.<TaskAddProcessEventReq, Boolean>getTaskProcessor(TaskEventEnum.ADD_PROCESS).doProcess(taskBaseAO);
        return Result.ok(result);
    }

    @ApiOperation("删除附件")
    @PostMapping("/deleteMessage")
    public Result<Boolean> deleteMessage(@RequestParam("processId") Long processId,
                                         @RequestParam("messageId") String messageId,
                                         @ApiIgnore @TaskAuth HeaderMessage headerMessage) {
        return Result.ok(taskFacade.deleteMessage(processId, messageId, headerMessage.getTaskAuthInfo()));
    }
}
