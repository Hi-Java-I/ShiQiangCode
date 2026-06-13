package com.naiterui.ehp.bs.patient.service.eventTrace.factory;

import cn.hutool.core.date.LocalDateTimeUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.constant.EventTraceConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.ClimactericEventTypeEnum;
import com.drstrong.health.eventtrace.enums.BaseEvent;
import com.drstrong.health.eventtrace.enums.EventCategoryEnum;
import com.drstrong.health.eventtrace.model.event.content.ActionProcessEventContent;
import com.drstrong.health.eventtrace.model.event.factory.BusinessEventRecordFactory;
import com.drstrong.health.eventtrace.model.event.request.BusinessEventRecordAddRequest;
import com.drstrong.health.user.enums.ActivityUserBindSourceEnum;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.domain.Patient;
import com.naiterui.ehp.bs.patient.dto.bind.ScanBindingDoctorRecordDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Configurable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @ClassName ScanBindingDoctorRecordFactory
 * @Description
 * @Author xuchenkang
 * @Date 2025/5/13 11:07
 */
@Slf4j
@Configurable
public class ScanBindingDoctorRecordFactory extends AbstractEventRecordFactory implements BusinessEventRecordFactory {
    private Doctor doctor;
    private Patient patient;
    private Integer source;
    private Integer bindBusinessType;

    public ScanBindingDoctorRecordFactory(Doctor doctor, Patient patient, Integer source, Integer bindBusinessType) {
        this.doctor = doctor;
        this.patient = patient;
        this.source = source;
        this.bindBusinessType = bindBusinessType;
    }

    @Override
    public List<BusinessEventRecordAddRequest> buildEventRecord(BaseEvent baseEvent) {
        List<BusinessEventRecordAddRequest> businessEventRecordAddRequests = new ArrayList<>();

        try {
            BusinessEventRecordAddRequest businessEventRecordAddRequest = buildClimactericScanBindDoctorRecord(doctor, patient, source, bindBusinessType);
            if (!Objects.isNull(businessEventRecordAddRequest)) {
                businessEventRecordAddRequests.add(businessEventRecordAddRequest);
            }
        } catch (Exception e) {
            log.error("扫码、绑定渠道入组埋点失败", e);
        }
        return businessEventRecordAddRequests;
    }

    private BusinessEventRecordAddRequest buildClimactericScanBindDoctorRecord(Doctor doctor, Patient patient, Integer source, Integer bindBusinessType) {
        if (Objects.isNull(doctor) || Objects.isNull(patient)) {
            return null;
        }
        ActionProcessEventContent eventContent = new ActionProcessEventContent();
        eventContent.setBusinessId(doctor.getUcUserId().toString());
        if (Objects.isNull(bindBusinessType)){
            bindBusinessType = ActivityUserBindSourceEnum.SCAN_BINDING_DOCTOR.getCode();
        }
        eventContent.setBusinessType(bindBusinessType.toString());
        eventContent.setDoctorId(doctor.getId());
        eventContent.setUcDoctorId(doctor.getUcUserId());
        eventContent.setPatientId(patient.getId());
        eventContent.setUcPatientId(patient.getUcUserId());
        ScanBindingDoctorRecordDTO scanBindingDoctorRecordDTO = new ScanBindingDoctorRecordDTO();
        scanBindingDoctorRecordDTO.setDoctor(doctor);
        scanBindingDoctorRecordDTO.setPatient(patient);
        scanBindingDoctorRecordDTO.setSource(source);
        eventContent.setBusinessDetail(JSON.toJSONString(scanBindingDoctorRecordDTO));

        BusinessEventRecordAddRequest recordAddRequest = new BusinessEventRecordAddRequest();
        recordAddRequest.setEventCategory(EventCategoryEnum.MIND_BODY_OBSERVATION.getCategory())
                .setBusinessType(EventTraceConstant.CLIMACTERIC_BIND_DOCTOR)
                .setBusinessId(doctor.getUcUserId().toString())
                .setEventContent(JSON.toJSONString(eventContent))
                .setEventTime(LocalDateTimeUtil.now())
                .setEventUserType(AccountTypeEnum.PATIENT.getValue())
                .setEventUser(patient.getUcUserId())
                .setEventType(ClimactericEventTypeEnum.CLIMACTERIC_BIND_DOCTOR_TYPE.getEventType())
                .setEventReason(ClimactericEventTypeEnum.CLIMACTERIC_BIND_DOCTOR_TYPE.getEventDesc());
        return recordAddRequest;
    }
}
