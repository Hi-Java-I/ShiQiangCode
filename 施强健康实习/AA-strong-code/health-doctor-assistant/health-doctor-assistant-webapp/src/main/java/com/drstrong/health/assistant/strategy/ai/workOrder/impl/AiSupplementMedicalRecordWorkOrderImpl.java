package com.drstrong.health.assistant.strategy.ai.workOrder.impl;

import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
import com.drstrong.health.assistant.feign.pro.CureFeignPlus;
import com.drstrong.health.assistant.feign.pro.DoctorFeignPlus;
import com.drstrong.health.assistant.feign.pro.PatientFeignPlus;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.model.request.ai.workOrder.AiWorkOrderCreateReq;
import com.drstrong.health.assistant.mq.service.WorkOrderEventService;
import com.drstrong.health.assistant.service.IWorkOrderService;
import com.drstrong.health.assistant.strategy.ai.workOrder.IAiWorkOrderStrategy;
import com.drstrong.health.common.mq.workOrder.base.CommonCreateWorkOrderMqMsg;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Slf4j
@Component("supplementRecord_issuance_workOrder")
public class AiSupplementMedicalRecordWorkOrderImpl implements IAiWorkOrderStrategy {

    @Resource
    private PatientFeignPlus patientFeignPlus;
    @Resource
    private DoctorFeignPlus doctorFeignPlus;
    @Autowired
    private WorkOrderEventService workOrderEventService;

    @Override
    public Set<Long> createWorkOrders(AiWorkOrderCreateReq req) {
        if (Objects.isNull(req)) {
            return new HashSet<>();
        }
        PatientVO patientVO = patientFeignPlus.selectByUcUserId(req.getUcPatientId());
        if (Objects.isNull(patientVO)) {
            return new HashSet<>();
        }
        DoctorVO doctorVO = doctorFeignPlus.selectByUcUserId(req.getUcDoctorId());
        if (Objects.isNull(doctorVO)) {
            return new HashSet<>();
        }

        WorkOrderEventRequest request = new WorkOrderEventRequest();
        request.setEventName(WorkOrderEventConstant.SUPPLEMENT_MEDICAL_RECORD_DA_CREATE_EVENT);
        CommonCreateWorkOrderMqMsg msg = new CommonCreateWorkOrderMqMsg();
        msg.setUcDoctorId(doctorVO.getUcUserId());
        msg.setUcPatientId(patientVO.getUcUserId());
        msg.setChatSummaryId(req.getChatSummaryId());
        msg.setIsComplaint(req.getIsComplaint());
        request.setRequest(msg);
        String workOrderId = workOrderEventService.sendEventHandle(request);
        if (StringUtil.isBlank(workOrderId)) {
            return new HashSet<>();
        }
        Set<Long> workOrderIdSet = new HashSet<>();
        workOrderIdSet.add(Long.valueOf(workOrderId));
        return workOrderIdSet;
    }
}
