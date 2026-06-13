package com.drstrong.health.assistant.mq.service.Impl.effectivenessEval;


import cn.strong.letao.work.order.model.request.invalid.EffectivenessEvalInvalidEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.feign.IRecomRemoteFeignClient;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.assistant.mq.service.Impl.BaseWorkOrderEventDeal;
import com.drstrong.health.common.followup.FollowUpMedicationScheduleVO;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.PostSaleFinishInvalidMedicationMqMsg;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

import static com.drstrong.health.assistant.constants.WorkOrderEventConstant.EFFECTIVENESS_EVAL_INVALID_EVENT;
import static com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventServiceImpl.WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX;

/**
 * 疗效判定工单
 */
@Slf4j
@Component(EFFECTIVENESS_EVAL_INVALID_EVENT + WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX)
public class EffectivenessEvalInvalidEventDealImpl extends BaseWorkOrderEventDeal implements IDealEventStrategy {
    @Autowired
    private IRecomRemoteFeignClient recomRemoteFeignClient;

    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        return Boolean.TRUE;
    }

    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {
    }

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        log.info("疗效判定工单自动完成主逻辑：{}", request);
        PostSaleFinishInvalidMedicationMqMsg msg = new ObjectMapper().convertValue(request.getRequest(), PostSaleFinishInvalidMedicationMqMsg.class);
        EffectivenessEvalInvalidEventReq req = buildBaseEventInfo(request, EffectivenessEvalInvalidEventReq.class);

        //获取用药计划中的医生、患者UcId
        Result<FollowUpMedicationScheduleVO> data = recomRemoteFeignClient.getPatientMedicationScheduleByRecomIdAndRecomType(msg.getRecomId(), msg.getRecomType());
        if (!data.isSuccess() || Objects.isNull(data.getData())) {
            return new JSONObject();
        }

        req.setPrescriptionId(data.getData().getPrescriptionId());
        req.setUcDoctorId(data.getData().getUcDoctorId());
        req.setUcPatientId(data.getData().getUcPatientId());
        req.setReason(msg.getReason());
        log.info("疗效判定工单自动完成参数：{}",req);
        return (JSONObject) JSONObject.toJSON(req);
    }

}
