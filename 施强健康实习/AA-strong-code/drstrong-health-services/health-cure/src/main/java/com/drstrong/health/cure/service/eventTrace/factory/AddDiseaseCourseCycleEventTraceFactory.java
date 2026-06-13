package com.drstrong.health.cure.service.eventTrace.factory;

import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.vo.fullcourseservices.DiseaseCourseCycleResponse;
import com.drstrong.health.cure.dto.trace.AddDiseaseCourseCycleEventTraceDto;
import com.drstrong.health.cure.plus.DoctorAssistantFeignPlus;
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
import java.util.Objects;

/**
 * @author liuqiuyi
 * @date 2024/11/18 14:04
 */
@Slf4j
@Component
public class AddDiseaseCourseCycleEventTraceFactory implements BusinessEventRecordFactory {

    @Resource
    EventTraceSDK eventTraceSdk;

    @Resource
    private DoctorAssistantFeignPlus doctorAssistantFeignPlus;

    @Override
    public List<BusinessEventRecordAddRequest> buildEventRecord(BaseEvent baseEvent) {
        AddDiseaseCourseCycleEventTraceDto diseaseCourseCycleEventDto = (AddDiseaseCourseCycleEventTraceDto) baseEvent;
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

    /**
     * 目前这里的埋点只用于日志查询，便于排查问题，没有与业务强绑定，所以这里出现异常不抛出，避免影响主业务流程
     *
     * @author liuqiuyi
     * @date 2024/11/30 14:38
     */
    public void sendEvent(AddDiseaseCourseCycleEventTraceDto diseaseCourseCycleEventDto) {
        try {
            // 1.查询医患进行中的全病程周期
            DiseaseCourseCycleResponse diseaseCourseCycleResponse = doctorAssistantFeignPlus.queryEffectiveCycle(diseaseCourseCycleEventDto.getUcDoctorId(), diseaseCourseCycleEventDto.getUcPatientId());
            if (Objects.isNull(diseaseCourseCycleResponse)) {
                log.error("未获取到医患全病程周期，不写入埋点数据，医患id为：{},{}", diseaseCourseCycleEventDto.getUcDoctorId(), diseaseCourseCycleEventDto.getUcPatientId());
                return;
            }
            diseaseCourseCycleEventDto.setDiseaseCourseCycleId(diseaseCourseCycleResponse.getId());
            // 2.写入埋点
            eventTraceSdk.preSaveBusinessEventRecord(diseaseCourseCycleEventDto, this);
        } catch (Exception e) {
            log.error("医患全病程周期写入埋点失败", e);
        }
    }
}
