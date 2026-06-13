package com.drstrong.health.assistant.controller.subTask;

import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import com.drstrong.health.assistant.enums.SubTaskBusinessTypeEnum;
import com.drstrong.health.assistant.model.SubTaskRecordVO;
import com.drstrong.health.assistant.model.request.subTask.BatchDealSubTaskRequest;
import com.drstrong.health.assistant.model.request.subTask.CompleteSubTaskRequest;
import com.drstrong.health.assistant.model.request.subTask.SubTaskUpdateRequest;
import com.drstrong.health.assistant.model.response.subTask.AdSubTaskRecordResponse;
import com.drstrong.health.assistant.model.response.subTask.ReserveSubTaskQueryListResponse;
import com.drstrong.health.assistant.model.response.subTask.WorkOrderSubTaskQueryListResponse;
import com.drstrong.health.assistant.service.ISubTaskService;
import com.drstrong.health.assistant.service.IWorkOrderService;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.UserUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2024/7/2
 */
@RestController
@RequestMapping("/subTask")
@Api(tags = "父子任务相关")
@Slf4j
public class SubTaskController {

    @Resource
    private ISubTaskService subTaskService;

    @Resource
    private IWorkOrderService iWorkOrderService;

    @Value("${visited.button.display}")
    private Boolean visitedButtonDisplay;

    @GetMapping("/reserve/query")
    @ApiOperation(value = "父子任务列表(复诊预约)")
    public Result<ReserveSubTaskQueryListResponse> reserveSubTaskQueryList(@RequestParam("workOrderId") Long workOrderId, @RequestParam("subTaskBusinessType") String subTaskBusinessType) {
        log.info("父子任务列表(复诊预约) workOrderId:{},subTaskBusinessType:{}", workOrderId, subTaskBusinessType);
        return Result.success(subTaskService.reserveSubTaskQueryList(workOrderId, subTaskBusinessType));
    }

    @PostMapping("/handle")
    @ApiOperation(value = "处理待办")
    public Result<Void> handleSubTask(@RequestBody SubTaskUpdateRequest subTaskUpdateRequest) {
        log.info("处理待办 subTaskUpdateRequest:{}", subTaskUpdateRequest);
        subTaskUpdateRequest.setOperatorUcUserId(UserUtil.getUserId());
        subTaskService.handleSubTask(subTaskUpdateRequest);
        return Result.success();
    }

    @PostMapping("/batchComplete")
    @ApiOperation(value = "完成待办")
    public Result<Void> batchCompleteSubTask(@RequestBody List<CompleteSubTaskRequest> completeSubTaskListRequest) {
        log.info("完成待办 completeSubTaskListRequest:{}", completeSubTaskListRequest);
        subTaskService.batchCompleteSubTask(completeSubTaskListRequest);
        return Result.success();
    }

    @GetMapping("/getTaskIdByBusinessId")
    @ApiOperation(value = "通过业务ID获取任务ID")
    public Result<List<AdSubTaskRecordResponse>> getTaskIdByBusinessId(@RequestParam("businessId") String businessId, @RequestParam("isParent") boolean isParent, @RequestParam("subTaskBusinessType") String subTaskBusinessType) {
        log.info("通过业务ID获取任务ID businessId:{} , isParent:{}, subTaskBusinessType:{}", businessId, isParent, subTaskBusinessType);
        return Result.success(subTaskService.getTaskIdByBusinessId(businessId, isParent, subTaskBusinessType));
    }

    @PostMapping("/updateStatusByWorkOrderId")
    @ApiOperation(value = "通过工单ID更新状态")
    Result<Void> updateStatusSubTaskByWorkOrderId(@RequestParam("workOrderId") Long workOrderId, @RequestParam("taskStatus") Integer taskStatus, @RequestParam("subTaskBusinessType") String subTaskBusinessType) {
        log.info("通过工单ID更新状态 workOrderId:{} , taskStatus:{} , subTaskBusinessType:{}", workOrderId, taskStatus, subTaskBusinessType);
        subTaskService.updateStatusSubTaskByWorkOrderId(workOrderId, taskStatus, subTaskBusinessType);
        return Result.success();
    }

    @GetMapping("/workOrder/subTask/query")
    @ApiOperation(value = "工单列表，复诊提醒工单子工单弹窗查询")
    public Result<List<WorkOrderSubTaskQueryListResponse>> workOrderSubTaskQueryList(@RequestParam("workOrderId") Long workOrderId, @RequestParam("subTaskBusinessType") String subTaskBusinessType) {
        log.info("工单列表，复诊提醒工单子工单弹窗查询 workOrderId:{},subTaskBusinessType:{}", workOrderId, subTaskBusinessType);
        return Result.success(subTaskService.workOrderSubTaskQueryList(workOrderId, subTaskBusinessType));
    }

    @GetMapping("/query/byWorkOrderId")
    @ApiOperation(value = "查询复诊提醒工单子待办详情列表")
    public Result<List<SubTaskRecordVO>> getSubTaskRecordVOList(@RequestParam("workOrderId") Long workOrderId) {
        return Result.success(subTaskService.getSubTaskRecordVOList(workOrderId));
    }

    @GetMapping("/deal/subTask/data")
    @ApiOperation(value = "临时接口处理线上数据")
    public Result<Void> dealSubTaskData() {
        log.info("临时接口处理线上数据");
        subTaskService.dealSubTaskData(SubTaskBusinessTypeEnum.BD_CURE_RESERVE_ORDER.getCode());
        return Result.success();
    }

    @GetMapping("/status/query")
    @ApiOperation(value = "获取子工单状态")
    public Result<String> querySubTaskStatusById(@RequestParam("taskId") Long taskId) {
        log.info("获取子工单状态-taskId:{}", taskId);
        return Result.success(subTaskService.querySubTaskStatusById(taskId), ResultStatus.SUCCESS.getMessage());
    }

    @PostMapping("/dealSubTask")
    @ApiOperation(value = "处理子工单状态留痕及日志")
    public Result<Void> dealSubTaskStatusByOrderId(@RequestBody BatchDealSubTaskRequest request) {
        log.info("处理子工单状态留痕及日志-BatchDealSubTaskRequest:{}", request);
        iWorkOrderService.dealSubTaskStatusByOrderId(request);
        return Result.success();
    }

    @PostMapping("/updateSubTaskStatusByWorkOrderId")
    @ApiOperation(value = "通过工单ID更新状态")
    Result<Void> updateSubTaskStatusByWorkOrderId(@RequestParam("workOrderId") Long workOrderId, @RequestParam("taskStatus") Integer taskStatus, @RequestParam("subTaskBusinessType") String subTaskBusinessType) {
        log.info("通过工单ID更新状态 workOrderId:{} , taskStatus:{} , subTaskBusinessType:{}", workOrderId, taskStatus, subTaskBusinessType);
        subTaskService.updateSubTaskStatusByWorkOrderId(workOrderId, taskStatus, subTaskBusinessType);
        return Result.success();
    }

    @PostMapping("/getFollowUpAppointmentConfirm")
    @ApiOperation(value = "查询复诊提醒已确认")
    public Result<Integer> getFollowUpAppointmentConfirm(@RequestBody List<Long> confirmIds){
        log.info("查询复诊提醒已确认复诊单 confirmIds:{}", confirmIds);
        return Result.success(subTaskService.getFollowUpAppointmentConfirm(confirmIds));
    }

    @PostMapping("/batchFollowUpAppointmentConfirm")
    @ApiOperation(value = "批量查询确认复诊提醒")
    public Result<Map<Long, Integer>> batchFollowUpAppointmentConfirm(@RequestBody Map<Long,List<Long>> doctorIdToAppointmentIdsMap){
        log.info("批量查询确认复诊提醒 doctorIdToAppointmentIdsMap:{}", doctorIdToAppointmentIdsMap);
        return Result.success(subTaskService.batchFollowUpAppointmentConfirm(doctorIdToAppointmentIdsMap));
    }
    @PostMapping("/getFollowUpAppointmentConfirmedPatients")
    @ApiOperation(value = "查询复诊提醒已确认患者")
    public Result<List<AdSubTaskRecordResponse>> getFollowUpAppointmentConfirmedPatients(@RequestBody List<Long> confirmIds){
        log.info("查询复诊提醒已确认复诊单 confirmIds:{}", confirmIds);
        return Result.success(subTaskService.getFollowUpAppointmentConfirmedPatients(confirmIds));
    }

    @ApiOperation(value = "通过工单ID查找所有的子待办")
    @GetMapping("/queryAdSubTaskRecordList")
    Result<List<AdSubTaskRecordResponse>> queryAdSubTaskRecordList(@RequestParam("workOrderId") Long workOrderId) {
        return Result.success(subTaskService.queryAdSubTaskRecordList(workOrderId));
    }

    @ApiOperation(value = "子待办中确认已复诊按钮显示")
    @GetMapping("/getVisitedButtonDisplay")
    public Result<Boolean> getVisitedButtonDisplay() {
        return Result.success(visitedButtonDisplay);
    }

    @ApiOperation(value = "通过子待办id批量查找所有的工单id")
    @PostMapping("/batchQueryWorkOrderIdBySubTaskIds")
    Result<Map<Long, Long>> batchQueryWorkOrderIdBySubTaskIds(@RequestBody List<Long> subTaskIds) {
        return Result.success(subTaskService.batchQueryWorkOrderIdBySubTaskIds(subTaskIds));
    }

    @PostMapping("/getAdSubTaskRecordsByReserveIds")
    @ApiOperation(value = "根据预约ID列表查询子任务记录")
    public Result<List<AdSubTaskRecordResponse>> getAdSubTaskRecordsByReserveIds(@RequestBody List<Long> reserveIds) {
        return Result.success(subTaskService.getAdSubTaskRecordsByReserveIds(reserveIds));
    }
    @PostMapping("/getAdSubTaskRecordsByWorkIds")
    @ApiOperation(value = "根据预约ID列表查询工单ID")
    public Result<List<WorkOrderInfoRespDto>> getAdSubTaskRecordsByWorkIds(@RequestBody List<Long> reserveIds) {
        return Result.success(subTaskService.getAdSubTaskRecordsByWorkIds(reserveIds));
    }
}
