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
public class ActivityProjectWomenOpenImRecordFactory implements BusinessEventRecordFactory {
    private ActivityEventTraceRequest activityEventTraceRequest;
    private PatientRemotePlus patientRemotePlus;

    public ActivityProjectWomenOpenImRecordFactory(ActivityEventTraceRequest activityEventTraceRequest,PatientRemotePlus patientRemotePlus){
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
            log.info("打开短信链接逻辑埋点，数据缺失");
            return null;
        }
        PatientVO patientVO = patientRemotePlus.selectByUcUserId(activityEventTraceRequest.getUcPatientId());
        if (Objects.isNull(patientVO)){
            log.info("打开短信链接逻辑埋点，患者不存在：{}",activityEventTraceRequest);
            return null;
        }

        ActivityProjectEventContent activityProjectEventContent = new ActivityProjectEventContent();
        activityProjectEventContent.setOrgId(activityEventTraceRequest.getOrgId());
        activityProjectEventContent.setProjectCode(activityEventTraceRequest.getProjectCode());
        activityProjectEventContent.setPatientId(patientVO.getId());
        activityProjectEventContent.setUcPatientId(patientVO.getUcUserId());
        activityProjectEventContent.setBusinessType(ActivityEventTraceEnum.OPEN_IM_MSG.getValue().toString());
        activityProjectEventContent.setScaleId(activityEventTraceRequest.getScaleId());

        BusinessEventRecordAddRequest recordAddRequest = new BusinessEventRecordAddRequest();
        recordAddRequest.setEventCategory(EventCategoryEnum.ACTIVITY_PROJECT.getCategory())
                .setBusinessType(EventTraceConstant.ACTIVITY_PROJECT_WOMEN_OPEN_IM_MSG)
                .setBusinessId(patientVO.getUcUserId().toString())
                .setEventContent(JSON.toJSONString(activityProjectEventContent))
                .setEventTime(LocalDateTimeUtil.now())
                .setEventUser(patientVO.getUcUserId())
                .setEventUserType(AccountTypeEnum.PATIENT.getValue())
                .setEventType(EventTraceConstant.ACTIVITY_PROJECT_WOMEN_OPEN_IM_MSG)
                .setEventReason(EventTraceConstant.ACTIVITY_PROJECT_WOMEN_OPEN_IM_MSG_REASON);

        return recordAddRequest;
    }
}
