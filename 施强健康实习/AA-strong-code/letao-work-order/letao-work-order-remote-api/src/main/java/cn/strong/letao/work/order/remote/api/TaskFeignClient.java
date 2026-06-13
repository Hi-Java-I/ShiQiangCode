package cn.strong.letao.work.order.remote.api;

import cn.strong.common.base.Page;
import cn.strong.common.base.Result;
import cn.strong.letao.work.order.model.request.task.*;
import cn.strong.letao.work.order.model.response.task.SelectTaskResp;
import cn.strong.letao.work.order.model.response.task.TaskCreateResp;
import cn.strong.letao.work.order.model.response.task.TaskTypeConfigResp;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.util.MultiValueMap;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 * 任务中心 接口调用客户端
 *
 * @author Mars
 * @date 2023/4/18 10:08
 */
@FeignClient(name = "letao-work-order", url = "${task-center.api.url:}", contextId = "task-center")
public interface TaskFeignClient {

    /* ================================================== 任务处理类接口 ======================================================== */
    @ApiOperation("创建任务")
    @PostMapping("/api/task/create")
    Result<Long> create(@RequestHeader MultiValueMap<String, String> headers, @RequestBody TaskCreateEventReq taskCreateEventReq);

    @ApiOperation("批量创建任务")
    @PostMapping("/api/task/multiCreate")
    Result<Boolean> multiCreate(@RequestHeader MultiValueMap<String, String> headers, @RequestBody List<TaskCreateEventReq> taskCreateEventReqList);

    @ApiOperation("批量创建任务并返回任务id列表")
    @PostMapping("/api/task/multiAdd")
    Result<List<TaskCreateResp>> multiAdd(@RequestHeader MultiValueMap<String, String> headers, @RequestBody List<TaskCreateEventReq> taskCreateEventReqList);

    @ApiOperation("修改任务")
    @PostMapping("/api/task/update")
    Result<Boolean> update(@RequestHeader MultiValueMap<String, String> headers, @RequestBody TaskUpdateEventReq taskUpdateEventReq);

    @ApiOperation("批量修改任务")
    @PostMapping("/api/task/multiUpdate")
    Result<Boolean> multiUpdate(@RequestHeader MultiValueMap<String, String> headers, @RequestBody List<TaskUpdateEventReq> taskUpdateEventReqList);

    @ApiOperation("认领任务")
    @PostMapping("/api/task/claim")
    Result<Boolean> claim(@RequestHeader MultiValueMap<String, String> headers, @RequestBody TaskClaimEventReq taskClaimEventReq);

    @ApiOperation("完成任务")
    @PostMapping("/api/task/complete")
    Result<Boolean> complete(@RequestHeader MultiValueMap<String, String> headers, @RequestBody TaskCompleteEventReq taskCompleteEventReq);

    @ApiOperation("批量完成任务")
    @PostMapping("/api/task/multiComplete")
    Result<Boolean> multiComplete(@RequestHeader MultiValueMap<String, String> headers, @RequestBody List<TaskCompleteEventReq> taskCompleteEventReqList);

    @ApiOperation("处理任务")
    @PostMapping("/api/task/deal")
    Result<Boolean> deal(@RequestHeader MultiValueMap<String, String> headers, @RequestBody TaskDealEventReq taskDealEventReq);

    @ApiOperation("拒绝任务")
    @PostMapping("/api/task/deny")
    Result<Boolean> deny(@RequestHeader MultiValueMap<String, String> headers, @RequestBody TaskDenyEventReq taskDenyEventReq);

    @ApiOperation("转派任务")
    @PostMapping("/api/task/transfer")
    Result<Boolean> transfer(@RequestHeader MultiValueMap<String, String> headers, @RequestBody TaskTransferEventReq taskTransferEventReq);

    @ApiOperation("失效任务")
    @PostMapping("/api/task/invalid")
    Result<Boolean> invalid(@RequestHeader MultiValueMap<String, String> headers, @RequestBody TaskInvalidEventReq taskInvalidEventReq);

    @ApiOperation("批量失效任务")
    @PostMapping("/api/task/multiInvalid")
    Result<Boolean> multiInvalid(@RequestHeader MultiValueMap<String, String> headers, @RequestBody List<TaskInvalidEventReq> taskInvalidEventReqList);

    @ApiOperation("撤回任务")
    @PostMapping("/api/task/revoke")
    Result<Boolean> revoke(@RequestHeader MultiValueMap<String, String> headers, @RequestBody TaskRevokeEventReq taskRevokeEventReq);

    @ApiOperation("批量撤回任务")
    @PostMapping("/api/task//multiRevoke")
    Result<Boolean> multiRevoke(@RequestHeader MultiValueMap<String, String> headers, @RequestBody List<TaskRevokeEventReq> taskRevokeEventReqList);

    @ApiOperation("删除任务")
    @PostMapping("/api/task/delete")
    Result<Boolean> delete(@RequestHeader MultiValueMap<String, String> headers, @RequestBody TaskDeleteEventReq taskDeleteEventReq);

    @ApiOperation("批量删除任务")
    @PostMapping("/api/task/multiDelete")
    Result<Void> multiDelete(@RequestHeader MultiValueMap<String, String> headers, @RequestBody List<TaskDeleteEventReq> taskDeleteEventReqList);

    @ApiOperation("任务类型配置创建或更新")
    @PostMapping("/api/task-config/create")
    Result<TaskTypeConfigResp> createTaskTypeConfig(@RequestBody TaskTypeConfigRequest request);


    /* ================================================== 任务查询类接口 ======================================================== */

    @ApiOperation("分页查询任务")
    @PostMapping("/api/task/query/page")
    Result<Page<SelectTaskResp>> queryTaskPage(@RequestBody SelectTaskPageReq queryReq, @RequestHeader MultiValueMap<String, String> headers);

    @ApiOperation("列表查询任务")
    @PostMapping("/api/task/query/list")
    Result<List<SelectTaskResp>> queryTaskList(@RequestBody SelectTaskListReq queryReq, @RequestHeader MultiValueMap<String, String> headers);

    @ApiOperation("列表查询任务ID列表")
    @PostMapping("/api/task/query/queryTaskIds")
    Result<List<Long>> queryTaskIds(@RequestBody SelectTaskListReq queryReq, @RequestHeader MultiValueMap<String, String> headers);

    @ApiOperation("根据任务ID获取任务数据")
    @GetMapping("/api/task/query/queryTaskById")
    Result<SelectTaskResp> queryTaskById(@Validated @RequestParam("taskId") Long taskId, @RequestHeader MultiValueMap<String, String> headers);

    @ApiOperation("根据任务id获取子任务列表")
    @PostMapping("/api/task/query/queryChildren")
    Result<List<SelectTaskResp>> queryChildren(@RequestParam("taskId") Long taskId, @RequestHeader MultiValueMap<String, String> headers);

    @ApiOperation("任务类型配置树获取")
    @PostMapping("/api/task-config/list")
    Result<List<TaskTypeConfigResp>> configList(@RequestHeader MultiValueMap<String, String> headers, @Validated @RequestBody TaskTypeQueryRequest request);

}
