//package cn.strong.letao.work.order.feign;
//
//import cn.strong.common.base.Page;
//import cn.strong.common.base.Result;
//import cn.strong.letao.work.order.model.request.task.*;
//import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
//import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderProcessRespDto;
//import cn.strong.letao.work.order.model.response.task.*;
//import io.swagger.annotations.ApiImplicitParam;
//import io.swagger.annotations.ApiOperation;
//import org.springframework.cloud.openfeign.FeignClient;
//import org.springframework.util.MultiValueMap;
//import org.springframework.validation.annotation.Validated;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.List;
//
//
///**
// * 任务中心 接口调用客户端
// *
// * @author Mars
// * @date 2023/4/18 10:08
// */
//@FeignClient(name = "letao-work-order", url = "${task-center.api.url:https://letao.cnstrong.cn/letao-work-order}", contextId = "task-center")
//public interface TaskFeignClient {
//
//    /** 任务处理类接口 */
//    @ApiOperation("创建任务")
//    @PostMapping("/api/task/create")
//    Result<Long> create(@RequestHeader MultiValueMap<String, String> headers, @RequestBody TaskCreateEventReq taskCreateEventReq);
//
//    @ApiOperation("批量创建任务")
//    @PostMapping("/api/task/multiCreate")
//    Result<Boolean> multiCreate(@RequestHeader MultiValueMap<String, String> headers, @RequestBody List<TaskCreateEventReq> taskCreateEventReqList);
//
//    @ApiOperation("批量创建任务并返回任务id列表")
//    @PostMapping("/api/task/multiAdd")
//    Result<List<TaskCreateResp>> multiAdd(@RequestHeader MultiValueMap<String, String> headers, @RequestBody List<TaskCreateEventReq> taskCreateEventReqList);
//
//    @ApiOperation("任务类型配置树获取")
//    @PostMapping("/api/task-config/list")
//    Result<List<TaskTypeConfigResp>> configList(@RequestHeader MultiValueMap<String, String> headers,@Validated @RequestBody TaskTypeQueryRequest request);
//
//    @ApiOperation("修改任务")
//    @PostMapping("/api/task/update")
//    Result<Boolean> update(@RequestHeader MultiValueMap<String, String> headers, @RequestBody TaskUpdateEventReq taskUpdateEventReq);
//
//    @ApiOperation("批量修改任务")
//    @PostMapping("/multiUpdate")
//    Result<Boolean> multiUpdate(@RequestHeader MultiValueMap<String, String> headers, @RequestBody List<TaskUpdateEventReq> taskUpdateEventReqList);
//
//    @ApiOperation("认领任务")
//    @PostMapping("/api/task/claim")
//    Result<Boolean> claim(@RequestHeader MultiValueMap<String, String> headers, @RequestBody TaskClaimEventReq taskClaimEventReq);
//
//    @ApiOperation("完成任务")
//    @PostMapping("/api/task/complete")
//    Result<Boolean> complete(@RequestHeader MultiValueMap<String, String> headers, @RequestBody TaskCompleteEventReq taskCompleteEventReq);
//
//    @ApiOperation("批量完成任务")
//    @PostMapping("/api/task/multiComplete")
//    Result<Boolean> multiComplete(@RequestHeader MultiValueMap<String, String> headers, @RequestBody List<TaskCompleteEventReq> taskCompleteEventReqList);
//
//    @ApiOperation("处理任务")
//    @PostMapping("/api/task/deal")
//    Result<Boolean> deal(@RequestHeader MultiValueMap<String, String> headers, @RequestBody TaskDealEventReq taskDealEventReq);
//
//    @ApiOperation("拒绝任务")
//    @PostMapping("/api/task/deny")
//    Result<Boolean> deny(@RequestHeader MultiValueMap<String, String> headers, @RequestBody TaskDenyEventReq taskDenyEventReq);
//
//    @ApiOperation("失效任务")
//    @PostMapping("/api/task/invalid")
//    Result<Boolean> invalid(@RequestHeader MultiValueMap<String, String> headers, @RequestBody TaskInvalidEventReq taskInvalidEventReq);
//
//    @ApiOperation("批量失效任务")
//    @PostMapping("/api/task/multiInvalid")
//    Result<Boolean> multiInvalid(@RequestHeader MultiValueMap<String, String> headers, @RequestBody List<TaskInvalidEventReq> taskInvalidEventReqList);
//
//    @ApiOperation("撤回任务")
//    @PostMapping("/api/task/revoke")
//    Result<Boolean> revoke(@RequestHeader MultiValueMap<String, String> headers, @RequestBody TaskRevokeEventReq taskRevokeEventReq);
//
//    @ApiOperation("批量撤回任务")
//    @PostMapping("/api/task//multiRevoke")
//    Result<Boolean> multiRevoke(@RequestHeader MultiValueMap<String, String> headers, @RequestBody List<TaskRevokeEventReq> taskRevokeEventReqList);
//
//    @ApiOperation("删除任务")
//    @PostMapping("/api/task/delete")
//    Result<Boolean> delete(@RequestHeader MultiValueMap<String, String> headers, @RequestBody TaskDeleteEventReq taskDeleteEventReq);
//
//    @ApiOperation("批量删除任务")
//    @PostMapping("/api/task/multiDelete")
//    Result<Void> multiDelete(@RequestHeader MultiValueMap<String, String> headers, @RequestBody List<TaskDeleteEventReq> taskDeleteEventReqList);
//
//    @ApiOperation("添加任务处理过程")
//    @PostMapping("/api/task/addProcess")
//    Result<Boolean> addProcess(@RequestHeader MultiValueMap<String, String> headers, @RequestBody TaskAddProcessEventReq taskAddProcessEventReq);
//
//    /** 任务查询类接口 */
//    @ApiOperation("我关联的任务")
//    @GetMapping("/api/task/query/queryById")
//    Result<WorkOrderInfoRespDto> queryById(@RequestParam("id") Long id, @RequestHeader MultiValueMap<String, String> headers);
//
//    @ApiOperation("根据id查询过程")
//    @PostMapping("/api/task/query/queryProcessPageById")
//    Result<Page<WorkOrderProcessRespDto>> queryProcessPageById(@RequestBody ProcessorPageRequest request, @RequestHeader MultiValueMap<String, String> headers);
//
//    @ApiOperation("分页查询任务")
//    @PostMapping("/api/task/query/page")
//    Result<Page<SelectTaskResp>> queryTaskPage(@RequestBody SelectTaskPageReq queryReq, @RequestHeader MultiValueMap<String, String> headers);
//
//    @ApiOperation("列表查询任务")
//    @PostMapping("/api/task/query/list")
//    Result<List<SelectTaskResp>> queryTaskList(@RequestBody SelectTaskListReq queryReq, @RequestHeader MultiValueMap<String, String> headers);
//
//    @ApiOperation("列表查询任务ID列表")
//    @PostMapping("/api/task/query/queryTaskIds")
//    Result<List<Long>> queryTaskIds(@RequestBody SelectTaskListReq queryReq, @RequestHeader MultiValueMap<String, String> headers);
//
//    @ApiOperation("分页查询任务处理过程")
//    @GetMapping("/api/task/query/processPage")
//    Result<Page<SelectTaskProcessResp>> queryTaskProcessPage(@RequestBody SelectTaskProcessPageReq queryReq, @RequestHeader MultiValueMap<String, String> headers);
//
//    @ApiOperation("列表查询任务处理过程")
//    @PostMapping("/api/task/query/processList")
//    Result<List<SelectTaskProcessResp>> queryTaskProcessList(@RequestBody SelectTaskProcessListReq queryReq, @RequestHeader MultiValueMap<String, String> headers);
//
//    @ApiOperation("查询各任务的最新处理过程列表")
//    @PostMapping("/api/task/query/latestProcessList")
//    Result<List<SelectTaskProcessResp>> queryLatestTaskProcessList(@RequestBody SelectLatestTaskProcessListReq queryReq, @RequestHeader MultiValueMap<String, String> headers);
//
//    @ApiOperation("根据任务ID获取任务数据")
//    @GetMapping("/api/task/query/queryTaskById")
//    Result<SelectTaskResp> queryTaskById(@Validated @RequestParam("taskId") Long taskId, @RequestHeader MultiValueMap<String, String> headers);
//
//    @ApiOperation("根据任务ID列表获取任务完成进度")
//    @PostMapping("/api/task/query/queryTaskCompleteProgress")
//    Result<List<TaskCompleteProgressResp>> queryTaskCompleteProgress(@RequestBody TaskIdListReq taskIdListReq, @RequestHeader MultiValueMap<String, String> headers);
//
//    @ApiOperation("条件查询任务关联列表")
//    @PostMapping("/api/task/query/queryTaskRelationList")
//    Result<List<TaskRelationResp>> queryTaskRelationList(@RequestBody SelectTaskRelationReq queryReq, @RequestHeader MultiValueMap<String, String> headers);
//
//    @ApiOperation("分页查询我创建或在ID列表中的")
//    @PostMapping("/api/task/query/queryTaskListByCreatedByOrIds")
//    Result<Page<SelectTaskResp>> queryTaskListByCreatedByOrIds(@RequestBody SelectTaskPageReq queryReq, @RequestHeader MultiValueMap<String, String> headers);
//
//    @ApiOperation("根据任务id获取子任务列表")
//    @PostMapping("/api/task/query/queryChildren")
//    Result<List<SelectTaskResp>> queryChildren(@RequestParam("taskId") Long taskId, @RequestHeader MultiValueMap<String, String> headers);
//
//    @ApiOperation("条件查询任务配置树列表")
//    @PostMapping("/api/task/type-config/list")
//    Result<List<TaskTypeConfigResp>> taskTypeConfigList(@RequestBody TaskTypeQueryRequest queryReq, @RequestHeader MultiValueMap<String, String> headers);
//
//    @ApiOperation("根据流程id查询任务处理过程")
//    @ApiImplicitParam(name = "id", value = "流程id", required = true, dataTypeClass = Long.class)
//    @GetMapping("/api/task/query/queryProcessById")
//    Result<SelectTaskProcessResp> queryProcessById(@RequestParam("id") Long id, @RequestHeader MultiValueMap<String, String> headers);
//
//    /** 任务统计类接口 */
//    @ApiOperation("任务概要统计")
//    @PostMapping("/api/task/stat/summary")
//    Result<TaskSummaryStatResp> summaryStat(@RequestBody TaskSummaryStatReq req, @RequestHeader MultiValueMap<String, String> headers);
//
//    @ApiOperation("任务处理情况")
//    @PostMapping("/api/task/stat/handling")
//    Result<List<TaskHandlingStatResp>> handlingStat(@RequestBody TaskHandlingStatReq req, @RequestHeader MultiValueMap<String, String> headers);
//
//    @ApiOperation("根据任务Ids获取任务集合")
//    @GetMapping("/api/task/query/queryTaskListByIds")
//    Result<List<SelectTaskResp>> queryTaskListByIds(@Validated @RequestParam(value = "taskIds") List<Long> taskIds, @RequestHeader MultiValueMap<String, String> headers);
//
//}
