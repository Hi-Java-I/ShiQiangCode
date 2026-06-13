package com.drstrong.health.assistant.mq.service.Impl.doctorNotReplay;

import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.create.DaFollowCreateEventReq;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.mq.service.IDealEventStrategy;
import com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventParent;
import com.drstrong.health.common.constant.WorkOrderConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.mq.DoctorAssistantMqMsg;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.mq.ToBeReceivedCreateEventMqMsg;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.imapi.domain.dto.PatientGroupChatIdDTO;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

import static com.drstrong.health.assistant.constants.WorkOrderEventConstant.DOCTOR_NO_REPLAY_CREATE_EVENT;
import static com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventServiceImpl.WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX;

/**
 * 医生未接诊工单
 */
@Slf4j
@Component(DOCTOR_NO_REPLAY_CREATE_EVENT + WORK_ORDER_EVENT_STRATEGY_BEAN_NAME_SUFFIX)
public class DoctorNotReplayEventDealImpl implements IDealEventStrategy {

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
        ToBeReceivedCreateEventMqMsg msg = new ObjectMapper().convertValue(request.getRequest(), ToBeReceivedCreateEventMqMsg.class);
        DaFollowCreateEventReq req = new DaFollowCreateEventReq();
        req.setEventName(request.getEventName());
        req.setRequestId(IdWorker.getId());
        req.setSource(WorkOrderConstant.SOURCE_PERSON);
        req.setExtraInfo(buildExtraInfo(msg));
        log.info("处方状态变更事件调用中台接口，入参为：{}", request);
        return (JSONObject) JSONObject.toJSON(req);
    }

    private HealthExtraInfo buildExtraInfo(ToBeReceivedCreateEventMqMsg msg) {
        HealthExtraInfo healthExtraInfo = new HealthExtraInfo();
        healthExtraInfo.setUcDoctorId(msg.getUcDoctorId());
        healthExtraInfo.setUcPatientId(msg.getUcPatientId());

        PatientVO patientVo = workOrderEventParent.getPatientInfoByUcId(msg.getUcPatientId());
        String patientName = patientVo.getName() == null ? patientVo.getNickName() : patientVo.getName();
        healthExtraInfo.setWorkOrderTask(String.format(WorkOrderEventConstant.DOCTOR_NO_REPLAY_CREATE_EVENT_WORK_ORDER_TASK, patientName));

        healthExtraInfo.setUcPatientId(patientVo.getUcUserId());
        healthExtraInfo.setPatientId(patientVo.getId());
        healthExtraInfo.setUcPatientName(patientName);
        healthExtraInfo.setIcon(patientVo.getHeadUrl() != null ? patientVo.getHeadUrl() : StringUtils.EMPTY);

        DoctorVO doctorVO = workOrderEventParent.getDoctorInfoByUcId(msg.getUcDoctorId());
        healthExtraInfo.setDoctorId(doctorVO.getId());
        healthExtraInfo.setUcDoctorId(doctorVO.getUcUserId());
        healthExtraInfo.setUcDoctorName(doctorVO.getName());

        // 如果ucId 存在则优先通过ucId 获取
        if (Objects.nonNull(msg.getUcDoctorId())) {
            BsUserInfoVO bsUserInfoVO = workOrderEventParent.getBdUserInfoByDoctorUcIdV2(msg.getUcDoctorId());
            if (!Objects.isNull(bsUserInfoVO)) {
                healthExtraInfo.setUcBDId(bsUserInfoVO.getUcUserId());
                healthExtraInfo.setUcBDName(bsUserInfoVO.getUserName());
                healthExtraInfo.setErpSn(bsUserInfoVO.getErpId());
            }
        }

        PatientGroupChatIdDTO dto = workOrderEventParent.getGroupInfoV2(msg.getUcPatientId(), msg.getUcDoctorId());
        healthExtraInfo.setDoctorPatientGroupId(dto.getGroupId());
        healthExtraInfo.setAssistantPatientGroupId(dto.getPrivateGroupId());

        healthExtraInfo.setReminderType(AccountTypeEnum.DOCTOR.getValue());
        healthExtraInfo.setReminder(doctorVO.getName());

        healthExtraInfo.setConsultId(msg.getConsultId());
        healthExtraInfo.setFreeType(msg.getFreeType());

        return healthExtraInfo;
    }


}
