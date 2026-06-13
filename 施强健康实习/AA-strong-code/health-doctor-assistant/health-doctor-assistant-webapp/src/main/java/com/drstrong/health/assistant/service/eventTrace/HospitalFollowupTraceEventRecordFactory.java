package com.drstrong.health.assistant.service.eventTrace;

import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.assistant.feign.pro.DoctorFeignPlus;
import com.drstrong.health.assistant.feign.pro.PatientFeignPlus;
import com.drstrong.health.common.constant.EventTraceConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.FullProcessEventTypeEnum;
import com.drstrong.health.common.response.hospital.followup.HospitalFollowupWorkOrderMsgResponse;
import com.drstrong.health.eventtrace.enums.BaseEvent;
import com.drstrong.health.eventtrace.enums.EventCategoryEnum;
import com.drstrong.health.eventtrace.model.event.content.ActionProcessEventContent;
import com.drstrong.health.eventtrace.model.event.factory.BusinessEventRecordFactory;
import com.drstrong.health.eventtrace.model.event.request.BusinessEventRecordAddRequest;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Configurable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @ClassName HospitalFollowupTraceEventRecordFactory
 * @Description
 * @Author xuchenkang
 * @Date 2024/12/12 11:58
 */
@Slf4j
@Configurable
public class HospitalFollowupTraceEventRecordFactory implements BusinessEventRecordFactory {
    private HospitalFollowupWorkOrderMsgResponse msgResponse;
    private DoctorFeignPlus doctorFeignPlus;
    private PatientFeignPlus patientFeignPlus;

    public HospitalFollowupTraceEventRecordFactory(HospitalFollowupWorkOrderMsgResponse msgResponse,DoctorFeignPlus doctorFeignPlus ,PatientFeignPlus patientFeignPlus) {
        this.msgResponse = msgResponse;
        this.doctorFeignPlus = doctorFeignPlus;
        this.patientFeignPlus = patientFeignPlus;
    }

    @Override
    public List<BusinessEventRecordAddRequest> buildEventRecord(BaseEvent baseEvent) {
        List<BusinessEventRecordAddRequest> businessEventRecordAddRequests = new ArrayList<>();

        BusinessEventRecordAddRequest businessEventRecordAddRequest = buildHospitalFollowupRecord(msgResponse);
        if (Objects.nonNull(businessEventRecordAddRequest)){
            businessEventRecordAddRequests.add(businessEventRecordAddRequest);
        }
        return businessEventRecordAddRequests;
    }

    private BusinessEventRecordAddRequest buildHospitalFollowupRecord(HospitalFollowupWorkOrderMsgResponse msgResponse){
        if (Objects.isNull(msgResponse) || Objects.isNull(msgResponse.getUcDoctorId()) || Objects.isNull(msgResponse.getUcPatientId()) || Objects.isNull(msgResponse.getId())) {
            log.info("批量记录埋点，通过埋点触发工单数据缺失msg:{}", msgResponse);
            return null;
        }
        BusinessEventRecordAddRequest request = new BusinessEventRecordAddRequest();
        DoctorVO doctorVO = doctorFeignPlus.selectByUcUserId(msgResponse.getUcDoctorId());
        PatientVO patientVO = patientFeignPlus.selectByUcUserId(msgResponse.getUcPatientId());
        if (Objects.isNull(doctorVO) || Objects.isNull(patientVO)) {
            log.info("批量记录埋点，通过埋点触发工单医生或患者不存在UcDoctorId:{} UcPatientId:{}", msgResponse.getUcDoctorId(), msgResponse.getUcPatientId());
            return null;
        }

        ActionProcessEventContent hospitalActionContent = new ActionProcessEventContent();
        hospitalActionContent.setUcPatientId(msgResponse.getUcPatientId());
        hospitalActionContent.setUcDoctorId(msgResponse.getUcDoctorId());
        hospitalActionContent.setBusinessId(msgResponse.getId().toString());
        hospitalActionContent.setPatientId(patientVO.getId());
        hospitalActionContent.setDoctorId(doctorVO.getId());
        hospitalActionContent.setBusinessDetail(JSON.toJSONString(msgResponse));

        request.setBusinessId(msgResponse.getId().toString())
                .setEventCategory(EventCategoryEnum.WORK_ORDER_FULL_PROCESS.getCategory())
                .setBusinessType(EventTraceConstant.HOSPITAL_FOLLOWUP_WORK_ORDER_TRACE)
                .setEventType(FullProcessEventTypeEnum.HOSPITAL_FOLLOW_UP_CREATE.getEventType())
                .setEventReason(FullProcessEventTypeEnum.HOSPITAL_FOLLOW_UP_CREATE.getEventDesc())
                .setEventUser(msgResponse.getUcPatientId())
                .setEventUserType(AccountTypeEnum.PATIENT.getValue())
                .setEventTime(LocalDateTimeUtil.now())
                .setEventContent(JSON.toJSONString(hospitalActionContent))
                .setRemarks(StrUtil.EMPTY);

        return request;
    }
}
