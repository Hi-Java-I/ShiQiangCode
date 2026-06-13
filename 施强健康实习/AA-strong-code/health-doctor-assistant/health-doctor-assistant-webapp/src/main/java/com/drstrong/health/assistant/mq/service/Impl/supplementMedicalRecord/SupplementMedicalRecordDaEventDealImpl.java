package com.drstrong.health.assistant.mq.service.Impl.supplementMedicalRecord;


import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.DaFollowCreateEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.assistant.mq.service.Impl.BaseWorkOrderEventDeal;
import com.drstrong.health.common.mq.workOrder.base.CommonCreateWorkOrderMqMsg;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import static com.drstrong.health.assistant.constants.WorkOrderEventConstant.SUPPLEMENT_MEDICAL_RECORD_DA_CREATE_EVENT;
import static com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventServiceImpl.WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX;

/**
 * 健管补充诊疗记录工单
 */
@Slf4j
@Component(SUPPLEMENT_MEDICAL_RECORD_DA_CREATE_EVENT + WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX)
public class SupplementMedicalRecordDaEventDealImpl extends BaseWorkOrderEventDeal implements IDealEventStrategy {

    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        return Boolean.TRUE;
    }

    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {
    }

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        CommonCreateWorkOrderMqMsg msg = new ObjectMapper().convertValue(request.getRequest(), CommonCreateWorkOrderMqMsg.class);
        DaFollowCreateEventReq req = buildBaseEventInfo(request, DaFollowCreateEventReq.class);
        req.setTitle(WorkOrderBusinessType.SUPPLEMENT_MEDICAL_RECORD.getName());
        HealthExtraInfo healthExtraInfo = new HealthExtraInfo();
        PatientVO patientVO = fillPatientInfoExtraInfo(msg, healthExtraInfo, Boolean.FALSE);
        fillDoctorInfoExtraInfo(msg, healthExtraInfo, Boolean.FALSE);
        fillBDInfoExtraInfo(msg, healthExtraInfo, Boolean.FALSE);
        fillImInfoExtraInfo(msg, healthExtraInfo, Boolean.FALSE);
        fillReminder(healthExtraInfo, patientVO);
        // 工单任务文案
        healthExtraInfo.setWorkOrderTask(String.format(WorkOrderEventConstant.SUPPLEMENT_MEDICAL_RECORD_CREATE_EVENT_WORK_ORDER_TASK, patientVO.getName() == null ? patientVO.getNickName() : patientVO.getName()));
        healthExtraInfo.setChatSummaryId(msg.getChatSummaryId());
        healthExtraInfo.setIsComplaint(msg.getIsComplaint());
        req.setExtraInfo(healthExtraInfo);
        req.setProcessTitle(WorkOrderEventConstant.SUPPLEMENT_MEDICAL_RECORD_CREATE_EVENT_PROCESS_TITLE);
        return (JSONObject) JSONObject.toJSON(req);
    }

}
