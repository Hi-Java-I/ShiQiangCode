package com.drstrong.health.user.service.eventTrace.factory;

import cn.hutool.core.date.LocalDateTimeUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.constant.EventTraceConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.eventtrace.enums.BaseEvent;
import com.drstrong.health.eventtrace.enums.EventCategoryEnum;
import com.drstrong.health.eventtrace.model.event.content.ActivityProjectEventContent;
import com.drstrong.health.eventtrace.model.event.factory.BusinessEventRecordFactory;
import com.drstrong.health.eventtrace.model.event.request.BusinessEventRecordAddRequest;
import com.drstrong.health.user.dto.request.activity.ActivityEventTraceRequest;
import com.drstrong.health.user.enums.ActivityEventTraceEnum;
import com.drstrong.health.user.remote.PatientRemotePlus;
import com.drstrong.health.user.vo.patient.PatientVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Configurable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @ClassName ActivityProjectWomenOpenImFactory
 * @Description
 * @Author xuchenkang
 * @Date 2025/9/9 17:59
 */
@Configurable
@Slf4j
public class ActivityProjectWomenReadPopRecordFactory implements BusinessEventRecordFactory {

    private ActivityEventTraceRequest activityEventTraceRequest;
    private PatientRemotePlus patientRemotePlus;

    public ActivityProjectWomenReadPopRecordFactory(ActivityEventTraceRequest activityEventTraceRequest,PatientRemotePlus patientRemotePlus){
        this.activityEventTraceRequest = activityEventTraceRequest;
        this.patientRemotePlus = patientRemotePlus;
    }

    @Override
    public List<BusinessEventRecordAddRequest> buildEventRecord(BaseEvent baseEvent) {
        List<BusinessEventRecordAddRequest> businessEventRecordAddRequestList = new ArrayList<>();
        BusinessEventRecordAddRequest request = buildBusinessEventRecord(activityEventTraceRequest);
        if (Objects.nonNull(request)){
            businessEventRecordAddRequestList.add(request);
        }

        return businessEventRecordAddRequestList;
    }

    private BusinessEventRecordAddRequest buildBusinessEventRecord(ActivityEventTraceRequest activityEventTraceRequest){
        if (Objects.isNull(activityEventTraceRequest)||Objects.isNull(activityEventTraceRequest.getUcPatientId())){
            log.info("查看科普埋点，数据缺失");
            return null;
        }
        PatientVO patientVO = patientRemotePlus.selectByUcUserId(activityEventTraceRequest.getUcPatientId());
        if (Objects.isNull(patientVO)){
            log.info("查看科普埋点，患者不存在：{}",activityEventTraceRequest);
            return null;
        }

        ActivityProjectEventContent activityProjectEventContent = new ActivityProjectEventContent();
        activityProjectEventContent.setOrgId(activityEventTraceRequest.getOrgId());
        activityProjectEventContent.setProjectCode(activityEventTraceRequest.getProjectCode());
        activityProjectEventContent.setPatientId(patientVO.getId());
        activityProjectEventContent.setUcPatientId(patientVO.getUcUserId());
        activityProjectEventContent.setBusinessType(ActivityEventTraceEnum.READ_POPULAR_SCIENCE.getValue().toString());
        activityProjectEventContent.setScaleId(activityEventTraceRequest.getScaleId());

        BusinessEventRecordAddRequest recordAddRequest = new BusinessEventRecordAddRequest();
        recordAddRequest.setEventCategory(EventCategoryEnum.ACTIVITY_PROJECT.getCategory())
                .setBusinessType(EventTraceConstant.ACTIVITY_PROJECT_WOMEN_READ_POPULAR_SCIENCE)
                .setBusinessId(patientVO.getUcUserId().toString())
                .setEventContent(JSON.toJSONString(activityProjectEventContent))
                .setEventTime(LocalDateTimeUtil.now())
                .setEventUser(patientVO.getUcUserId())
                .setEventUserType(AccountTypeEnum.PATIENT.getValue())
                .setEventType(EventTraceConstant.ACTIVITY_PROJECT_WOMEN_READ_POPULAR_SCIENCE)
                .setEventReason(EventTraceConstant.ACTIVITY_PROJECT_WOMEN_READ_POPULAR_SCIENCE_REASON);

        return recordAddRequest;
    }
}
