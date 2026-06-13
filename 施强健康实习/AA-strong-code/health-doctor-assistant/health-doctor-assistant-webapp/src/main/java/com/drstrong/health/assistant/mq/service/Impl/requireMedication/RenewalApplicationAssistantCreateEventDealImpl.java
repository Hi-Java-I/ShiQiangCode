package com.drstrong.health.assistant.mq.service.Impl.requireMedication;

import cn.strong.letao.work.order.constants.WorkOrderPriority;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.RenewalApplicationCreateEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constant.DoctorAssistantConstant;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.assistant.mq.service.Impl.BaseWorkOrderEventDeal;
import com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventParent;
import com.drstrong.health.common.constant.WorkOrderConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.mq.RenewalApplicationCreateEventMsg;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.drstrong.health.assistant.constants.WorkOrderEventConstant.REQUIRE_MEDICATION_ASSISTANT_CREATE_EVENT;
import static com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventServiceImpl.WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX;

/**
 * @author liping
 * @version 1.0
 * @title RenewalApplicationAssistantCreateEventDealImpl
 * @description
 * @create 2024/7/29
 */
@Slf4j
@Component(REQUIRE_MEDICATION_ASSISTANT_CREATE_EVENT + WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX)
public class RenewalApplicationAssistantCreateEventDealImpl extends BaseWorkOrderEventDeal implements IDealEventStrategy {

    @Autowired
    private WorkOrderEventParent workOrderEventParent;

    @Override
    public Boolean preventRepeatCheck(WorkOrderEventRequest request) {
        return Boolean.TRUE;
    }

    @Override
    public void preventRepeat(WorkOrderEventRequest request, JSONObject response) {
    }

    @Override
    public JSONObject dealEventRequest(WorkOrderEventRequest request) {
        RenewalApplicationCreateEventMsg msg = new ObjectMapper().convertValue(request.getRequest(), RenewalApplicationCreateEventMsg.class);
        BsUserInfoVO bdVo = workOrderEventParent.getBdUserInfoByOldDoctorId(msg.getDoctorId());
        RenewalApplicationCreateEventReq req = new RenewalApplicationCreateEventReq();
        if (bdVo == null) {
            request.setSendEvent(false);
            return new JSONObject();
        }
        req.setEventName(request.getEventName());
        req.setRequestId(IdWorker.getId());
        HealthExtraInfo healthExtraInfo = buildExtraInfo(msg, bdVo);
        req.setExtraInfo(healthExtraInfo);
        req.setBelongUserErpSn(bdVo.getErpId());
        req.setSource(WorkOrderConstant.SOURCE_SYSTEM);
        req.setPriority(WorkOrderPriority.HIGH.getCode());
        return (JSONObject) JSONObject.toJSON(req);
    }

    private HealthExtraInfo buildExtraInfo(RenewalApplicationCreateEventMsg msg, BsUserInfoVO bdVo) {
        HealthExtraInfo healthExtraInfo = new HealthExtraInfo();
        PatientVO patientVO = fillPatientInfoExtraInfo(msg, healthExtraInfo, Boolean.TRUE);
        DoctorVO doctorVO = fillDoctorInfoExtraInfo(msg, healthExtraInfo, Boolean.TRUE);
        fillImInfoExtraInfo(msg, healthExtraInfo, Boolean.TRUE);
        healthExtraInfo.setUcBDId(bdVo.getUcUserId());
        healthExtraInfo.setUcBDName(bdVo.getUserName());
        healthExtraInfo.setErpSn(bdVo.getErpId());
        healthExtraInfo.setMedicationRequireId(msg.getMedicationRequireId());
        String patientName = patientVO.getName() == null ? patientVO.getNickName() : patientVO.getName();
        if (Objects.nonNull(msg.getBacklogType()) && msg.getBacklogType() == 1) {
            //续方库存不足文案
            healthExtraInfo.setWorkOrderTask(String.format(DoctorAssistantConstant.STOCK_NOT_ENOUGH_TASK, patientName, formatDrugNames(msg.getSkuNames()), doctorVO.getName()));
        } else {
            // 工单任务文案
            healthExtraInfo.setWorkOrderTask(String.format(DoctorAssistantConstant.RENEWAL_APPLICATION_TASK, patientName));
        }
        // 提醒人
        healthExtraInfo.setReminderType(AccountTypeEnum.DOCTOR.getValue());
        healthExtraInfo.setReminder(doctorVO.getName());
        healthExtraInfo.setParentWorkOrderId(Long.valueOf(msg.getBdWorkOrderId()));
        return healthExtraInfo;
    }

    private String formatDrugNames(List<String> drugs) {
        if (drugs == null || drugs.isEmpty()) {
            return "";
        }
        return drugs.stream()
                .map(drug -> "（" + drug + "）")
                .collect(Collectors.joining("、"));
    }

}
