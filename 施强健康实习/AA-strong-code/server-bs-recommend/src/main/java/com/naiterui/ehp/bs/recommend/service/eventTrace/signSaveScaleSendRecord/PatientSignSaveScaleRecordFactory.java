package com.naiterui.ehp.bs.recommend.service.eventTrace.signSaveScaleSendRecord;

import cn.hutool.core.date.LocalDateTimeUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.constant.EventTraceConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.MindBodyEventTypeEnum;
import com.drstrong.health.common.enums.PhaseEnum;
import com.drstrong.health.eventtrace.enums.BaseEvent;
import com.drstrong.health.eventtrace.enums.EventCategoryEnum;
import com.drstrong.health.eventtrace.model.event.content.ActionProcessEventContent;
import com.drstrong.health.eventtrace.model.event.factory.BusinessEventRecordFactory;
import com.drstrong.health.eventtrace.model.event.request.BusinessEventRecordAddRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Configurable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


/**
 * @author wuheng
 */
@Slf4j
@Configurable
public class PatientSignSaveScaleRecordFactory implements BusinessEventRecordFactory {

    private String businessId;
    private ActionProcessEventContent actionProcessEventContent;
    private boolean isCompensation;

    public PatientSignSaveScaleRecordFactory(String businessId, ActionProcessEventContent actionProcessEventContent, boolean isCompensation) {
        this.businessId = businessId;
        this.actionProcessEventContent = actionProcessEventContent;
        this.isCompensation = isCompensation;
    }

    /**
     * 根据事件类型生成工单相关的埋点事件记录
     */
    @Override
    public List<BusinessEventRecordAddRequest> buildEventRecord(BaseEvent baseEvent) {
        List<BusinessEventRecordAddRequest> businessEventRecordAddRequests = new ArrayList<>();

        try {
            log.info("开始处理2,4周量表预生成埋点,exectionId={}, actionProcessEventContent={}", businessId, actionProcessEventContent);

            BusinessEventRecordAddRequest businessEventRecordAddRequest = buildMindBodyObservationRecord(actionProcessEventContent);
            if (!Objects.isNull(businessEventRecordAddRequest)){
                businessEventRecordAddRequests.add(businessEventRecordAddRequest);
            }
        } catch (Exception e) {
            log.error("开始处理2,4周量表预生成埋点失败", e);
        }

        return businessEventRecordAddRequests;
    }

    private BusinessEventRecordAddRequest buildMindBodyObservationRecord(ActionProcessEventContent actionProcessEventContent) {
        ActionProcessEventContent mindBodyObservationEventContent = new ActionProcessEventContent();
        BeanUtils.copyProperties(actionProcessEventContent, mindBodyObservationEventContent);
        mindBodyObservationEventContent.setBusinessId(businessId);
        BusinessEventRecordAddRequest request = new BusinessEventRecordAddRequest();
        request.setEventCategory(EventCategoryEnum.MIND_BODY_OBSERVATION.getCategory())
                .setBusinessType(EventTraceConstant.MIND_BODY_PATIENT_SAVE_SEND_SCALE_TYPE)
                .setBusinessId(businessId)
                .setEventContent(JSON.toJSONString(mindBodyObservationEventContent))
                .setEventTime(LocalDateTimeUtil.now())
                .setEventUserType(AccountTypeEnum.PATIENT.getValue())
                .setEventUser(actionProcessEventContent.getUcPatientId())
                .setEventType(MindBodyEventTypeEnum.MIND_BODY_SIGN_PATIENT_SAVE_SEND_SCALE_RECORD.getEventType())
                .setEventReason(MindBodyEventTypeEnum.MIND_BODY_SIGN_PATIENT_SAVE_SEND_SCALE_RECORD.getEventDesc());
        return request;
    }
}
