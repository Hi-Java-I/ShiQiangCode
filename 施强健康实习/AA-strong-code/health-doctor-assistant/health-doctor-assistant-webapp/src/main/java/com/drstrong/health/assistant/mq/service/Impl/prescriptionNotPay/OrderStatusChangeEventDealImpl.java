package com.drstrong.health.assistant.mq.service.Impl.prescriptionNotPay;

import cn.strong.letao.work.order.model.request.invalid.OrderStatusChangeEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
import com.drstrong.health.assistant.feign.pro.RecomFeignPlus;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.common.constant.PrescriptionConstant;
import com.drstrong.health.common.mq.RecomStatusJudgeMqMsg;
import com.drstrong.health.common.utils.IdWorker;
import com.fasterxml.jackson.databind.ObjectMapper;
import jodd.util.ThreadUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @author liping
 * @since 2022/11/24
 * 待购工单-处方失效事件
 */
@Slf4j
@Component("orderStatusChangeEventDeal")
public class OrderStatusChangeEventDealImpl implements IDealEventStrategy {

    @Autowired
    private RecomFeignPlus recomFeignPlus;

    @Value("${order.status.change.switch:true}")
    private boolean orderStatusChangeSwitch;

    @Value("${order.status.change.sleep:500}")
    private long orderStatusChangeSleep;

    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        return Boolean.TRUE;
    }

    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {
    }

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        RecomStatusJudgeMqMsg msg = new ObjectMapper().convertValue(request.getRequest(), RecomStatusJudgeMqMsg.class);
        OrderStatusChangeEventReq req = new OrderStatusChangeEventReq();
        req.setEventName(request.getEventName());
        req.setRequestId(IdWorker.getId());
        req.setPrescriptionStatus(msg.getPrescriptionStatus());
        req.setPrescriptionId(msg.getRecomId());
        req.setReason(msg.getReason());
        getRecomStatus(req);
        log.info("处方状态变更事件调用中台接口，入参为：{}", request);
        return (JSONObject) JSONObject.toJSON(req);
    }

    private void getRecomStatus(OrderStatusChangeEventReq req) {
        if (orderStatusChangeSwitch && PrescriptionConstant.EVENT_INVALID == req.getPrescriptionStatus()) {
            ThreadUtil.sleep(orderStatusChangeSleep);
            Integer recomStatus = recomFeignPlus.getRecomStatus(req.getPrescriptionId());
            log.info("获取处方状态 recomId :{}, recomStatus:{}", req.getPrescriptionId(), recomStatus);
            if (PrescriptionConstant.EVENT_RECOM_CANCEL == recomStatus) {
                req.setProcessTitle(WorkOrderEventConstant.ORDER_STATUS_CHANGE_CANCEL_EVENT_PROCESS_TITLE);
            } else if (PrescriptionConstant.EVENT_RECOM_INVALID == recomStatus) {
                req.setProcessTitle(WorkOrderEventConstant.ORDER_STATUS_CHANGE_INVALID_EVENT_PROCESS_TITLE);
            }
        }
    }

}
