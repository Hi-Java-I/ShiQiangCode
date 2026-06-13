package com.drstrong.health.assistant.controller.inner;

import com.drstrong.health.assistant.model.request.DaEvaluationWorkOrderReq;
import com.drstrong.health.assistant.model.response.SatisfactionEvaluationResp;
import com.drstrong.health.assistant.remote.api.work.SatisfactionEvaluationRemoteApi;
import com.drstrong.health.assistant.service.DaEvaluationWorkOrderService;
import com.drstrong.health.assistant.service.IDaSatisfactionEvaluationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Author: zsy
 * @Date: 2024/9/2 15:20
 */
@RestController
@RequestMapping("/inner/doctor-assistant/satisfactionEvaluation")
@Slf4j
public class InnerSatisfactionEvaluationController implements SatisfactionEvaluationRemoteApi {

    @Autowired
    private IDaSatisfactionEvaluationService evaluationService;
    @Resource
    private DaEvaluationWorkOrderService daEvaluationWorkOrderService;


    @Override
    public List<SatisfactionEvaluationResp> listByWorkOrderId(Long workOrderId) {
        return evaluationService.listByWorkOrderId(workOrderId);
    }

    @Override
    public List<SatisfactionEvaluationResp> listByWorkOrderIds(List<Long> workOrderIds) {
        return daEvaluationWorkOrderService.listByWorkOrderIds(workOrderIds);
    }

    @Override
    public List<SatisfactionEvaluationResp> list(DaEvaluationWorkOrderReq daEvaluationWorkOrderReq) {
        return daEvaluationWorkOrderService.list(daEvaluationWorkOrderReq);
    }
}
