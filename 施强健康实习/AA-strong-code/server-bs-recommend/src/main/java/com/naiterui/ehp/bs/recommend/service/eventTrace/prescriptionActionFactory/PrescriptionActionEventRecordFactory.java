package com.naiterui.ehp.bs.recommend.service.eventTrace.prescriptionActionFactory;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.drstrong.health.common.constant.EventTraceConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.EventUser;
import com.drstrong.health.eventtrace.enums.BaseEvent;
import com.drstrong.health.eventtrace.enums.EventCategoryEnum;
import com.drstrong.health.eventtrace.model.event.content.PrescriptionActionEventContent;
import com.drstrong.health.eventtrace.model.event.factory.BusinessEventRecordFactory;
import com.drstrong.health.eventtrace.model.event.request.BusinessEventRecordAddRequest;
import com.naiterui.ehp.bp.support.utils.AssertUtils;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceRelation;
import com.naiterui.ehp.bs.recommend.remote.IAdAssistantFeignClient;
import com.naiterui.ehp.bs.recommend.service.eventTrace.factory.AbstractRecommendDoctorNewEventRecordFactory;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceRelationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Configurable;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Configurable
public class PrescriptionActionEventRecordFactory extends AbstractRecommendDoctorNewEventRecordFactory implements BusinessEventRecordFactory {

    private IAdAssistantFeignClient adAssistantFeignClient;

    private IPrescriptionInstanceRelationService instanceRelationService;

    private PrescriptionActionEventContent prescriptionActionEventContent;

    public PrescriptionActionEventRecordFactory(IAdAssistantFeignClient adAssistantFeignClient, IPrescriptionInstanceRelationService instanceRelationService, PrescriptionActionEventContent prescriptionActionEventContent) {
        this.adAssistantFeignClient = adAssistantFeignClient;
        this.instanceRelationService = instanceRelationService;
        this.prescriptionActionEventContent = prescriptionActionEventContent;
    }

    /**
     * 根据事件类型生成工单相关的埋点事件记录
     */
    @Override
    public List<BusinessEventRecordAddRequest> buildEventRecord(BaseEvent baseEvent) {
        List<BusinessEventRecordAddRequest> businessEventRecordAddRequests = new ArrayList<>();
        handlePrescriptionActionTrace(businessEventRecordAddRequests);
        log.info("构建开方行为埋点参数结果:businessEventRecordAddRequests={}", businessEventRecordAddRequests);
        return businessEventRecordAddRequests;
    }

    private void handlePrescriptionActionTrace(List<BusinessEventRecordAddRequest> businessEventRecordAddRequests) {

        String userActionBusinessCode = prescriptionActionEventContent.getUserActionBusinessCode();
        AssertUtils.notTrue(StrUtil.isEmpty(userActionBusinessCode), "诊断不存在");

        try {
            PrescriptionInstanceRelation prescriptionInstanceRelation = instanceRelationService.queryByInstanceSn(userActionBusinessCode);
            if (ObjectUtil.isNull(prescriptionInstanceRelation)) {
                log.error("处方实例不存在,instanceSn:{}", userActionBusinessCode);
            }
            BusinessEventRecordAddRequest request = new BusinessEventRecordAddRequest();
            request.setBusinessId(userActionBusinessCode)
                    .setCorrelationId(StrUtil.EMPTY)
                    .setEventCategory(EventCategoryEnum.PRESCRIPTION_ACTION.getCategory())
                    .setBusinessType(EventCategoryEnum.PRESCRIPTION_ACTION.getCategory())
                    .setEventContent(buildPrescriptionActionContent(prescriptionInstanceRelation, prescriptionActionEventContent))
                    .setEventReason(EventTraceConstant.RECOMMEND_TRACE_REASON_PRESCRIPTION_ACTION)
                    .setEventType(EventCategoryEnum.PRESCRIPTION_ACTION.getCategory())
                    .setEventUser(prescriptionInstanceRelation.getUcDoctorId())
                    .setEventUserType(AccountTypeEnum.DOCTOR.getValue())
                    .setEventTime(prescriptionInstanceRelation.getCreatedAt())
                    .setRemarks(StrUtil.EMPTY);
            businessEventRecordAddRequests.add(request);
        } catch (Exception e) {
            log.error("处理医生开方行为埋点失败 handlePrescriptionActionTrace error instanceSn={}", userActionBusinessCode, e);
            throw new BusinessException("处理医生开方行为埋点失败");
        }
    }


    private String buildPrescriptionActionContent(PrescriptionInstanceRelation prescriptionInstanceRelation, PrescriptionActionEventContent prescriptionActionEventContent) {
        List<EventUser> eventUsers = buildCommonEventUser(prescriptionInstanceRelation.getDoctorId(), prescriptionInstanceRelation.getUcDoctorId(), prescriptionInstanceRelation.getUcPatientId(), adAssistantFeignClient);
        prescriptionActionEventContent.setUcPatientId(prescriptionInstanceRelation.getUcPatientId());
        prescriptionActionEventContent.setUcDoctorId(prescriptionInstanceRelation.getUcDoctorId());
        prescriptionActionEventContent.setEventUser(JSONArray.toJSONString(eventUsers));
        return JSON.toJSONString(prescriptionActionEventContent);
    }


}
