package com.drstrong.health.assistant.remote.api.work;

import com.drstrong.health.assistant.model.request.DaEvaluationWorkOrderReq;
import com.drstrong.health.assistant.model.response.SatisfactionEvaluationResp;
import com.drstrong.health.common.constant.ServiceNameConstants;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @Author: zsy
 * @Date: 2024/9/2 15:24
 */
@FeignClient(value = ServiceNameConstants.DOCTOR_ASSISTANT, path = "/inner/doctor-assistant/satisfactionEvaluation")
public interface SatisfactionEvaluationRemoteApi {

    @ApiOperation("根据工单查询关联满意度")
    @GetMapping("/query/listByWorkOrderId")
    List<SatisfactionEvaluationResp> listByWorkOrderId(@RequestParam("workOrderId") Long workOrderId);

    @ApiOperation("根据工单批量查询满意度结果")
    @PostMapping("/query/listByWorkOrderIds")
    List<SatisfactionEvaluationResp> listByWorkOrderIds(@RequestBody List<Long> workOrderIds);

    @ApiOperation("根据工单批量查询满意度结果")
    @PostMapping("/query")
    List<SatisfactionEvaluationResp> list(@RequestBody DaEvaluationWorkOrderReq daEvaluationWorkOrderReq);

}
