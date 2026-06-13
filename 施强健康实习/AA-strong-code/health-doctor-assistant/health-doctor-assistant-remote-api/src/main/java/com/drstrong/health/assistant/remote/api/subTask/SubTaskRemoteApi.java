package com.drstrong.health.assistant.remote.api.subTask;

import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import com.drstrong.health.assistant.model.request.subTask.BatchDealSubTaskRequest;
import com.drstrong.health.assistant.model.request.subTask.CompleteSubTaskRequest;
import com.drstrong.health.assistant.model.response.subTask.AdSubTaskRecordResponse;
import com.drstrong.health.assistant.model.response.subTask.WorkOrderSubTaskQueryListResponse;
import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2024/7/5
 */
@FeignClient(value = ServiceNameConstants.DOCTOR_ASSISTANT)
public interface SubTaskRemoteApi {

    @PostMapping("/subTask/batchComplete")
    Result<Void> batchCompleteSubTask(@RequestBody List<CompleteSubTaskRequest> completeSubTaskListRequest);

    @GetMapping("/subTask/getTaskIdByBusinessId")
    Result<List<AdSubTaskRecordResponse>> getTaskIdByBusinessId(@RequestParam("businessId") String businessId, @RequestParam("isParent") boolean isParent, @RequestParam("subTaskBusinessType") String subTaskBusinessType);

    @PostMapping("/subTask/updateStatusByWorkOrderId")
    Result<Void> updateStatusSubTaskByWorkOrderId(@RequestParam("workOrderId") Long workOrderId, @RequestParam("taskStatus") Integer taskStatus, @RequestParam("subTaskBusinessType") String subTaskBusinessType);

    @GetMapping("/subTask/workOrder/subTask/query")
    Result<List<WorkOrderSubTaskQueryListResponse>> workOrderSubTaskQueryList(@RequestParam("workOrderId") Long workOrderId, @RequestParam("subTaskBusinessType") String subTaskBusinessType);

    @PostMapping("/subTask/dealSubTask")
    Result<Void> dealSubTaskStatusByOrderId(@RequestBody BatchDealSubTaskRequest request);

    @PostMapping("/subTask/updateSubTaskStatusByWorkOrderId")
    Result<Void> updateSubTaskStatusByWorkOrderId(@RequestParam("workOrderId") Long workOrderId, @RequestParam("taskStatus") Integer taskStatus, @RequestParam("subTaskBusinessType") String subTaskBusinessType);

    @PostMapping("/subTask/getFollowUpAppointmentConfirm")
    Result<Integer> getFollowUpAppointmentConfirm(@RequestBody List<Long> confirmIds);

    @PostMapping("/subTask/batchFollowUpAppointmentConfirm")
    Result<Map<Long, Integer>> batchFollowUpAppointmentConfirm(@RequestBody Map<Long,List<Long>> doctorIdToAppointmentIdsMap);

    @PostMapping("/subTask/getFollowUpAppointmentConfirmedPatients")
    Result<List<AdSubTaskRecordResponse>> getFollowUpAppointmentConfirmedPatients(@RequestBody List<Long> confirmIds);

    @GetMapping("/subTask/queryAdSubTaskRecordList")
    Result<List<AdSubTaskRecordResponse>> queryAdSubTaskRecordList(@RequestParam("workOrderId") Long workOrderId);

    @PostMapping("/subTask/batchQueryWorkOrderIdBySubTaskIds")
    Result<Map<Long, Long>> batchQueryWorkOrderIdBySubTaskIds(@RequestBody List<Long> subTaskIds);

    @PostMapping("/subTask/getAdSubTaskRecordsByReserveIds")
    @ApiOperation(value = "根据预约ID列表查询广告子任务记录")
    Result<List<AdSubTaskRecordResponse>> getAdSubTaskRecordsByReserveIds(@RequestBody List<Long> reserveIds);

    @PostMapping("/subTask/getAdSubTaskRecordsByWorkIds")
    @ApiOperation(value = "根据预约ID列表查询工单ID")
    Result<List<WorkOrderInfoRespDto>> getAdSubTaskRecordsByWorkIds(@RequestBody List<Long> reserveIds);

}
