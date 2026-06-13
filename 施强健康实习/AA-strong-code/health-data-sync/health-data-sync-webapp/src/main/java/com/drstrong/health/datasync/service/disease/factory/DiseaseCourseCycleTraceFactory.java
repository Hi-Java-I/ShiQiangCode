package com.drstrong.health.datasync.service.disease.factory;

import cn.hutool.core.lang.Assert;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.datasync.model.dto.DiseaseCourseCycleEventDto;
import com.drstrong.health.eventtrace.enums.BaseEvent;
import com.drstrong.health.eventtrace.enums.EventCategoryEnum;
import com.drstrong.health.eventtrace.model.event.factory.BusinessEventRecordFactory;
import com.drstrong.health.eventtrace.model.event.request.BusinessEventRecordAddRequest;
import com.drstrong.health.eventtrace.remote.api.EventTraceSDK;
import com.google.common.collect.Lists;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author liuqiuyi
 * @date 2024/11/18 14:04
 */
@Component
public class DiseaseCourseCycleTraceFactory implements BusinessEventRecordFactory {

    @Resource
    EventTraceSDK eventTraceSdk;

    @Override
    public List<BusinessEventRecordAddRequest> buildEventRecord(BaseEvent baseEvent) {
        DiseaseCourseCycleEventDto diseaseCourseCycleEventDto = (DiseaseCourseCycleEventDto) baseEvent;
        // 组装数据
        BusinessEventRecordAddRequest request = new BusinessEventRecordAddRequest();
        request.setEventCategory(EventCategoryEnum.DISEASE_COURSE_CYCLE.getCategory())
                .setBusinessId(String.valueOf(diseaseCourseCycleEventDto.getDiseaseCourseCycleId()))
                .setCorrelationId(diseaseCourseCycleEventDto.getBusinessSourceId())
                .setBusinessType(diseaseCourseCycleEventDto.getCourseCycleBusinessTypeEnum().getBusinessCode())
                .setEventType(diseaseCourseCycleEventDto.getCourseCycleBusinessTypeEnum().getBusinessCode())
                .setEventReason(diseaseCourseCycleEventDto.getCourseCycleBusinessTypeEnum().getValue())
                .setEventContent(diseaseCourseCycleEventDto.getCycleBusinessDetailInfo())
                .setEventUser(diseaseCourseCycleEventDto.getUcPatientId())
                .setEventUserType(AccountTypeEnum.PATIENT.getValue())
                .setEventTime(diseaseCourseCycleEventDto.getBusinessTime());
        return Lists.newArrayList(request);
    }

    public void sendEvent(DiseaseCourseCycleEventDto diseaseCourseCycleEventDto) {
        Boolean sendResult = eventTraceSdk.preSaveBusinessEventRecord(diseaseCourseCycleEventDto, this);
        Assert.isTrue(sendResult, () -> new BusinessException("写入埋点失败"));
    }
}
