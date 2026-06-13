package com.drstrong.health.assistant.controller.inner;

import com.alibaba.nacos.api.utils.StringUtils;
import com.drstrong.health.assistant.model.request.AllocateOneWorkOrderRequest;
import com.drstrong.health.assistant.model.request.EvaluationPushRequest;
import com.drstrong.health.assistant.model.request.HaveWorkRecordRequest;
import com.drstrong.health.assistant.model.request.workOrder.WorkOrderFromBdToDaRequest;
import com.drstrong.health.assistant.model.response.WorkOrderFollowupProcessTitleVO;
import com.drstrong.health.assistant.service.IWorkOrderService;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.utils.DateUtil;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@Slf4j
@RequestMapping("/inner/doctor-assistant/autoComplete")
public class InnerAutoCompleteController {

    @Resource
    private IWorkOrderService workOrderService;

    @ApiOperation(value = "查询是否有工作痕迹")
    @PostMapping("/haveWorkRecord")
    public CommonResponse<Boolean> haveWorkRecord(@RequestBody HaveWorkRecordRequest request) {
        log.info("查询是否有工作痕迹 autoComplete HaveWorkRecordRequest:{}",request);
        return workOrderService.haveWorkRecord(request);
    }

    @ApiOperation(value = "系统推送满意度卡片")
    @PostMapping("/evaluationPush")
    CommonResponse<Void> evaluationPush(@RequestBody EvaluationPushRequest request) {
        log.info("系统推送满意度卡片 autoComplete EvaluationPushRequest:{}",request);
        workOrderService.evaluationPush(request);
        return CommonResponse.success();
    }

    @ApiOperation(value = "重新分配一条工单")
    @PostMapping("/allocateOneWorkOrder")
    CommonResponse<Void> allocateOneWorkOrder(@RequestBody @Valid AllocateOneWorkOrderRequest request) {
        log.info("系统重新分配一条 autoComplete AllocateOneWorkOrderRequest:{}",request);
        workOrderService.sendAllocateOneWorkOrderMq(request.getErpId(), request.getUserName());
        return CommonResponse.success();
    }

    @ApiOperation(value = "判断复诊提醒bd工单是否可以生成健管工单")
    @GetMapping("/judgeIfGenerateDaWorkOrder")
    CommonResponse<List<Long>> judgeIfGenerateDaWorkOrder(@RequestBody @Valid List<Long> ucDoctorIds) {
        log.info("判断复诊提醒bd工单是否可以生成健管工单  ucDoctorIds:{}", ucDoctorIds);
        return CommonResponse.success(workOrderService.judgeIfGenerateDaWorkOrder(LocalDate.now(), ucDoctorIds));
    }

    @ApiOperation(value = "复诊提醒工单从bd变为da工单")
    @PostMapping("/bdToDaWorkOrder")
    CommonResponse<Void> bdToDaWorkOrder(@RequestBody @Valid List<WorkOrderFromBdToDaRequest> requestList) {
        log.info("复诊提醒工单从bd变为da工单 autoComplete WorkOrderFromBdToDaRequest:{}",requestList);
        workOrderService.bdToDaWorkOrder(requestList);
        return CommonResponse.success();
    }

    @ApiOperation(value = "复诊提醒工单查询是否完成或部分完成")
    @PostMapping("/getIfFinishBdSubTask")
    CommonResponse<List<WorkOrderFollowupProcessTitleVO>> getIfFinishBdSubTask(@RequestBody @Valid List<Long> workOrderIds) {
        log.info("复诊提醒工单查询是否完成或部分完成 autoComplete getIfFinishBdSubTask:{}",workOrderIds);
        return CommonResponse.success(workOrderService.getIfFinishBdSubTask(workOrderIds));
    }
}
