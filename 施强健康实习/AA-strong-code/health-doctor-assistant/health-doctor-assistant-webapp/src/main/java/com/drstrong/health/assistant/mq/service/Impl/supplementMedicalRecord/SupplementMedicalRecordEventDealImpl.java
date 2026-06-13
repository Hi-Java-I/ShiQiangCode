package com.drstrong.health.assistant.mq.service.Impl.supplementMedicalRecord;


import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.SaleCreateEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.assistant.mq.service.Impl.BaseWorkOrderEventDeal;
import com.drstrong.health.common.mq.workOrder.business.SupplementMedicalRecordCreateMqMsg;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import static com.drstrong.health.assistant.constants.WorkOrderEventConstant.SUPPLEMENT_MEDICAL_RECORD_CREATE_EVENT;
import static com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventServiceImpl.WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX;

/**
 * 补充诊疗记录工单
 */
@Slf4j
@Component(SUPPLEMENT_MEDICAL_RECORD_CREATE_EVENT + WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX)
public class SupplementMedicalRecordEventDealImpl extends BaseWorkOrderEventDeal implements IDealEventStrategy {

    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        return Boolean.TRUE;
    }

    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {
    }

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        SupplementMedicalRecordCreateMqMsg msg = new ObjectMapper().convertValue(request.getRequest(), SupplementMedicalRecordCreateMqMsg.class);
        SaleCreateEventReq req = buildBaseEventInfo(request, SaleCreateEventReq.class);
        req.setTitle(WorkOrderBusinessType.SUPPLEMENT_MEDICAL_RECORD.getName());
        HealthExtraInfo healthExtraInfo = new HealthExtraInfo();
        PatientVO patientVO = fillPatientInfoExtraInfo(msg, healthExtraInfo, Boolean.FALSE);
        fillDoctorInfoExtraInfo(msg, healthExtraInfo, Boolean.FALSE);
        fillBDInfoExtraInfo(msg, healthExtraInfo, Boolean.TRUE);
        fillImInfoExtraInfo(msg, healthExtraInfo, Boolean.FALSE);
        fillReminder(healthExtraInfo, patientVO);
        // 工单任务文案
        healthExtraInfo.setWorkOrderTask(String.format(WorkOrderEventConstant.SUPPLEMENT_MEDICAL_RECORD_CREATE_EVENT_WORK_ORDER_TASK, patientVO.getName() == null ? patientVO.getNickName() : patientVO.getName()));
        req.setExtraInfo(healthExtraInfo);
        req.setBelongUserErpSn(healthExtraInfo.getErpSn());
        // req.setProcessTitle(String.format(WorkOrderEventConstant.SUPPLEMENT_MEDICAL_RECORD_CREATE_EVENT_PROCESS_TITLE, patientVO.getName() == null ? patientVO.getNickName() : patientVO.getName()));
        req.setProcessTitle(WorkOrderEventConstant.SUPPLEMENT_MEDICAL_RECORD_CREATE_EVENT_PROCESS_TITLE);
        return (JSONObject) JSONObject.toJSON(req);
    }

}
