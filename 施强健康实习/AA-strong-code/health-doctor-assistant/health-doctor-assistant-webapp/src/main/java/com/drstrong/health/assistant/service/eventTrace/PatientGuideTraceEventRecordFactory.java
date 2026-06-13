package com.drstrong.health.assistant.service.eventtrace;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.assistant.entity.MedicalGuideRecordEntity;
import com.drstrong.health.assistant.model.request.PatientGuideTraceEventReq;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.PatientGuideTraceEventTypeEnum;
import com.drstrong.health.eventtrace.enums.BaseEvent;
import com.drstrong.health.eventtrace.enums.EventCategoryEnum;
import com.drstrong.health.eventtrace.model.event.content.PatientGuideEventContent;
import com.drstrong.health.eventtrace.model.event.factory.BusinessEventRecordFactory;
import com.drstrong.health.eventtrace.model.event.request.BusinessEventRecordAddRequest;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Configurable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * @author huangpeng
 * @description PatientGuideTraceEventRecordFactory
 * @since 2024/12/10
 */

@Configurable
@Slf4j
public class PatientGuideTraceEventRecordFactory implements BusinessEventRecordFactory {

    private PatientGuideTraceEventReq patientGuideTraceEventReq;

    private MedicalGuideRecordEntity medicalGuideRecordEntity;

    public PatientGuideTraceEventRecordFactory(PatientGuideTraceEventReq patientGuideTraceEventReq, MedicalGuideRecordEntity medicalGuideRecordEntity) {
        this.patientGuideTraceEventReq = patientGuideTraceEventReq;
        this.medicalGuideRecordEntity = medicalGuideRecordEntity;
    }

    @Override
    public List<BusinessEventRecordAddRequest> buildEventRecord(BaseEvent baseEvent) {
        List<BusinessEventRecordAddRequest> businessEventRecordAddRequestList = Lists.newArrayList();
        BusinessEventRecordAddRequest request = new BusinessEventRecordAddRequest();
        PatientGuideEventContent patientGuideEventContent = PatientGuideEventContent.builder()
                .ucPatientId(patientGuideTraceEventReq.getUcPatientId())
                .userSource(medicalGuideRecordEntity.getUserSource())
                .ucDoctorId(patientGuideTraceEventReq.getUcDoctrorId())
                .bindSource(patientGuideTraceEventReq.getBindSource())
                .guideRecordId(medicalGuideRecordEntity.getId())
                .guideGroupId(medicalGuideRecordEntity.getGroupId())
                .summaryId(patientGuideTraceEventReq.getSummaryId())
                .intentionMedicalDoctor(patientGuideTraceEventReq.getIntentionMedicalDoctor())
                .addressId(patientGuideTraceEventReq.getAddressId())
                .departmentId(patientGuideTraceEventReq.getDepartmentId())
                .name(patientGuideTraceEventReq.getName())
                .hospitalName(patientGuideTraceEventReq.getHospitalName())
                .departmentID(patientGuideTraceEventReq.getDepartmentID())
                .cityId(patientGuideTraceEventReq.getCityId())
                .useAIRecommendFlag(patientGuideTraceEventReq.getUseAIRecommendFlag())
                .build();
        request.setBusinessId(patientGuideTraceEventReq.getBussinessId())
                .setCorrelationId(patientGuideTraceEventReq.getCorrelationId())
                .setEventCategory(EventCategoryEnum.PATIENT_GUIDE.getCategory())
                .setBusinessType(patientGuideTraceEventReq.getBussinessType())
                .setEventType(patientGuideTraceEventReq.getEventType())
                .setEventContent(JSON.toJSONString(patientGuideEventContent))
                .setEventReason(PatientGuideTraceEventTypeEnum.getByValue(patientGuideTraceEventReq.getEventType()).getDescription())
                .setEventUser(patientGuideTraceEventReq.getUcPatientId())
                .setEventUserType(AccountTypeEnum.PATIENT.getValue())
                .setEventTime(Objects.nonNull(patientGuideTraceEventReq.getLocalDateTimeNow()) ? patientGuideTraceEventReq.getLocalDateTimeNow() : LocalDateTime.now())
                .setRemarks(StrUtil.EMPTY);
        businessEventRecordAddRequestList.add(request);
        return businessEventRecordAddRequestList;
    }

}

