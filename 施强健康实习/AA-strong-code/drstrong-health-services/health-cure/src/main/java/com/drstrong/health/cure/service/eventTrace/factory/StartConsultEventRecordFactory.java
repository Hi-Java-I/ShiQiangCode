package com.drstrong.health.cure.service.eventTrace.factory;

import com.drstrong.health.common.constant.EventTraceConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.cure.constants.BusinessConstant;
import com.drstrong.health.cure.entity.CureConsult;
import com.drstrong.health.eventtrace.enums.BaseEvent;
import com.drstrong.health.eventtrace.model.event.content.ConsultEventContent;
import com.drstrong.health.eventtrace.model.event.factory.BusinessEventRecordFactory;
import com.drstrong.health.eventtrace.model.event.request.BusinessEventRecordAddRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Configurable;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Configurable
public class StartConsultEventRecordFactory extends AbstractConsultEventRecordFactory implements BusinessEventRecordFactory {
    private CureConsult cureConsult ;  //一整个问诊表
    private String eventDetail;        //事件详细描述

    private Integer coreUserType;      //核心用户类型

    public StartConsultEventRecordFactory(CureConsult cureConsult,String eventDetail ,Integer coreUserType) {
        this.cureConsult=cureConsult;
        this.eventDetail=eventDetail;
        this.coreUserType=coreUserType;
    }

    /**
     * 根据事件类型生成问诊相关的埋点事件记录
     */
    @Override
    public List<BusinessEventRecordAddRequest> buildEventRecord(BaseEvent baseEvent) {
        List<BusinessEventRecordAddRequest> businessEventRecordAddRequests = new ArrayList<>();

        try {
            log.info("开始处理发起问诊埋点, cureConsult={}", cureConsult);
            ConsultEventContent startConsultContent = super.buildConsultContent(cureConsult,eventDetail,coreUserType);
            BusinessEventRecordAddRequest recordAddRequest = super.buildBaseEventRequest(startConsultContent);
            recordAddRequest.setEventType(EventTraceConstant.CONSULT_TRACE_TYPE_START) //事件类型
                    .setEventReason(EventTraceConstant.CONSULT_TRACE_REASON_START)     //事件描述
                    .setEventUserType(startConsultContent.getCureConsult().getCreatorType());  //事件用户类型

            Long eventUser = startConsultContent.getCureConsult().getCreatorType().equals(BusinessConstant.CreatorType.DOCTOR_ASSISTANT)?
                    startConsultContent.getCureConsult().getDoctorAssistantId():startConsultContent.getCureConsult().getCreatedBy();
            recordAddRequest.setEventUser(eventUser);  //事件用户
            businessEventRecordAddRequests.add(recordAddRequest);

        } catch (Exception e) {
            log.error("处理发起问诊异常，cureConsult={}", cureConsult.getId(), e);
        }
        return businessEventRecordAddRequests;
    }
}
