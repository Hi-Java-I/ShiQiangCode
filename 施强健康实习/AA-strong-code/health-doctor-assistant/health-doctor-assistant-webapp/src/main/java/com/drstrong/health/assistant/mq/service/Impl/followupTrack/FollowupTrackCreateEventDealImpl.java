package com.drstrong.health.assistant.mq.service.Impl.followupTrack;


import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.DaFollowCreateEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.assistant.mq.service.Impl.BaseWorkOrderEventDeal;
import com.drstrong.health.common.mq.workOrder.business.FollowupTrackCreateMqMsg;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import static com.drstrong.health.assistant.constants.WorkOrderEventConstant.FOLLOWUP_TRACK_CREATE_EVENT;
import static com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventServiceImpl.WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX;

/**
 * 复诊跟踪工单
 */
@Slf4j
@Component(FOLLOWUP_TRACK_CREATE_EVENT + WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX)
public class FollowupTrackCreateEventDealImpl extends BaseWorkOrderEventDeal implements IDealEventStrategy {

    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        return Boolean.TRUE;
    }

    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {
    }

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        FollowupTrackCreateMqMsg msg = new ObjectMapper().convertValue(request.getRequest(), FollowupTrackCreateMqMsg.class);
        DaFollowCreateEventReq req = buildBaseEventInfo(request, DaFollowCreateEventReq.class);
        req.setTitle(WorkOrderBusinessType.FOLLOWUP_TRACK.getName());
        HealthExtraInfo healthExtraInfo = fillExtraInfo(msg);
        req.setExtraInfo(healthExtraInfo);
        return (JSONObject) JSONObject.toJSON(req);
    }

    private HealthExtraInfo fillExtraInfo(FollowupTrackCreateMqMsg msg) {
        HealthExtraInfo healthExtraInfo = new HealthExtraInfo();
        PatientVO patientVO = fillPatientInfoExtraInfo(msg, healthExtraInfo, Boolean.FALSE);
        fillDoctorInfoExtraInfo(msg, healthExtraInfo, Boolean.FALSE);
        fillBDInfoExtraInfo(msg, healthExtraInfo, Boolean.FALSE);
        fillImInfoExtraInfo(msg, healthExtraInfo, Boolean.FALSE);
        fillReminder(healthExtraInfo, patientVO);
        // 工单任务文案
        healthExtraInfo.setWorkOrderTask(String.format(WorkOrderEventConstant.FOLLOWUP_TRACK_CREATE_EVENT_WORK_ORDER_TASK, patientVO.getName() == null ? patientVO.getNickName() : patientVO.getName()));
        healthExtraInfo.setCureReserveId(msg.getCureReserveId());
        healthExtraInfo.setChatSummaryId(msg.getChatSummaryId());
        healthExtraInfo.setIsComplaint(msg.getIsComplaint());
        return healthExtraInfo;
    }

}
