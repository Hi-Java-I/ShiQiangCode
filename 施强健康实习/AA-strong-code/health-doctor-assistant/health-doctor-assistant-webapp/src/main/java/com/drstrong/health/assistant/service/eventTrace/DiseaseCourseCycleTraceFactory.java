package com.drstrong.health.assistant.service.eventtrace;

import cn.hutool.core.lang.Assert;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.assistant.dto.trace.DiseaseCourseCycleEventDto;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.eventtrace.enums.BaseEvent;
import com.drstrong.health.eventtrace.enums.EventCategoryEnum;
import com.drstrong.health.eventtrace.model.event.factory.BusinessEventRecordFactory;
import com.drstrong.health.eventtrace.model.event.request.BusinessEventRecordAddRequest;
import com.drstrong.health.eventtrace.remote.api.EventTraceSDK;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * @author liuqiuyi
 * @date 2024/11/18 14:04
 */
@Slf4j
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
        ArrayList<BusinessEventRecordAddRequest> businessEventRecordAddRequestArrayList = Lists.newArrayList(request);
        log.info("医患全病程周期，写入埋点中心的参数为：{}", JSONUtil.toJsonStr(businessEventRecordAddRequestArrayList));
        return businessEventRecordAddRequestArrayList;
    }

    public void sendEvent(DiseaseCourseCycleEventDto diseaseCourseCycleEventDto) {
        Boolean sendResult = eventTraceSdk.preSaveBusinessEventRecord(diseaseCourseCycleEventDto, this);
        Assert.isTrue(sendResult, () -> new BusinessException("医患全病程周期写入埋点失败"));
    }
}
