package com.naiterui.ehp.bs.emr.service.eventTrace.factory;

import cn.hutool.core.date.LocalDateTimeUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.drstrong.health.common.constant.EventTraceConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.MindBodyEventTypeEnum;
import com.drstrong.health.eventtrace.enums.BaseEvent;
import com.drstrong.health.eventtrace.enums.EventCategoryEnum;
import com.drstrong.health.eventtrace.model.event.content.ActionProcessEventContent;
import com.drstrong.health.eventtrace.model.event.content.DiagnosisActionProcessEventContent;
import com.drstrong.health.eventtrace.model.event.content.ItemActionProcessEventContent;
import com.drstrong.health.eventtrace.model.event.factory.BusinessEventRecordFactory;
import com.drstrong.health.eventtrace.model.event.request.BusinessEventRecordAddRequest;
import com.drstrong.health.user.enums.ActivityUserBindSourceEnum;
import com.naiterui.ehp.bs.emr.entity.mongo.PatientDisease;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Configurable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @ClassName SupplementMedicalRecordFactory
 * @Description
 * @Author xuchenkang
 * @Date 2025/3/17 17:17
 */
@Slf4j
@Configurable
public class SupplementMedicalRecordFactory extends AbstractEventRecordFactory implements BusinessEventRecordFactory {
    private PatientDisease patientDisease;

    public SupplementMedicalRecordFactory(PatientDisease patientDisease) {
        this.patientDisease = patientDisease;
    }

    @Override
    public List<BusinessEventRecordAddRequest> buildEventRecord(BaseEvent baseEvent) {
        List<BusinessEventRecordAddRequest> businessEventRecordAddRequests = new ArrayList<>();
        try {
            BusinessEventRecordAddRequest businessEventRecordAddRequest = buildMindBodyObservationRecord(patientDisease);
            if (!Objects.isNull(businessEventRecordAddRequest)) {
                businessEventRecordAddRequests.add(businessEventRecordAddRequest);
            }
        } catch (Exception e) {
            log.error("诊疗记录埋点失败", e);
        }
        return businessEventRecordAddRequests;
    }

    private BusinessEventRecordAddRequest buildMindBodyObservationRecord(PatientDisease patientDisease) {
        if (Objects.isNull(patientDisease) || Objects.isNull(patientDisease.getId())) {
            return null;
        }
        ActionProcessEventContent mindBodyObservationEventContent = new ActionProcessEventContent();
        mindBodyObservationEventContent.setBusinessId(patientDisease.getId());
        mindBodyObservationEventContent.setBusinessType(ActivityUserBindSourceEnum.SUPPLEMENT_TYPE.getCode().toString());
        mindBodyObservationEventContent.setDoctorId(patientDisease.getDoctorId());
        mindBodyObservationEventContent.setUcDoctorId(patientDisease.getUcDoctorId());
        mindBodyObservationEventContent.setPatientId(patientDisease.getPatientId());
        mindBodyObservationEventContent.setUcPatientId(patientDisease.getUcPatientId());
        //获取商品信息
        if (Objects.nonNull(patientDisease.getPrescriptionInfo()) && CollectionUtils.isNotEmpty(patientDisease.getPrescriptionInfo().getMedicationNames())) {
            List<ItemActionProcessEventContent> itemList = new ArrayList<>();
            for (String name : patientDisease.getPrescriptionInfo().getMedicationNames()) {
                ItemActionProcessEventContent item = new ItemActionProcessEventContent();
                item.setItemName(name);
                item.setCycle(Objects.nonNull(patientDisease.getPrescriptionInfo().getMedicineCycle()) ? patientDisease.getPrescriptionInfo().getMedicineCycle().doubleValue() : null);
                itemList.add(item);
            }
            mindBodyObservationEventContent.setItemList(itemList.stream().distinct().collect(Collectors.toList()));
        }

        //获取诊断信息
        if (CollectionUtils.isNotEmpty(patientDisease.getDiagnosisList())) {
            List<DiagnosisActionProcessEventContent> diagnosisList = new ArrayList<>();
            for (PatientDisease.Diagnosis diagnosis : patientDisease.getDiagnosisList()) {
                DiagnosisActionProcessEventContent diagnosisActionProcessEventContent = new DiagnosisActionProcessEventContent();
                diagnosisActionProcessEventContent.setDiagnosesId(String.valueOf(diagnosis.getDiagnosisId()));
                diagnosisList.add(diagnosisActionProcessEventContent);
            }
            mindBodyObservationEventContent.setDiagnosisList(diagnosisList.stream().distinct().collect(Collectors.toList()));
        }

        BusinessEventRecordAddRequest request = new BusinessEventRecordAddRequest();
        request.setEventCategory(EventCategoryEnum.MIND_BODY_OBSERVATION.getCategory())
                .setBusinessType(EventTraceConstant.MIND_BODY_SUPPLEMENT_MEDICAL)
                .setBusinessId(patientDisease.getId())
                .setEventContent(JSON.toJSONString(mindBodyObservationEventContent))
                .setEventTime(LocalDateTimeUtil.now())
                .setEventUserType(patientDisease.getCreateType())
                .setEventUser(patientDisease.getCreateId())
                .setEventType(MindBodyEventTypeEnum.MIND_BODY_SUPPLEMENT.getEventType())
                .setEventReason(MindBodyEventTypeEnum.MIND_BODY_SUPPLEMENT.getEventDesc())
        ;
        return request;
    }
}
