package com.naiterui.ehp.bs.recommend.service.eventTrace.factory;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.drstrong.health.common.constant.EventTraceConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.EventUser;
import com.drstrong.health.common.mq.RecommendTraceMqMsg;
import com.drstrong.health.eventtrace.enums.BaseEvent;
import com.drstrong.health.eventtrace.enums.EventCategoryEnum;
import com.drstrong.health.eventtrace.model.event.content.PrescriptionEventContent;
import com.drstrong.health.eventtrace.model.event.factory.BusinessEventRecordFactory;
import com.drstrong.health.eventtrace.model.event.request.BusinessEventRecordAddRequest;
import com.naiterui.ehp.bs.recommend.bean.*;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceMedicationPolicy;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceRelation;
import com.naiterui.ehp.bs.recommend.dao.*;
import com.naiterui.ehp.bs.recommend.remote.IAdAssistantFeignClient;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceMedicationPolicyService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceRelationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Configurable;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Slf4j
@Configurable
public class RecommendDoctorNewEventRecordFactory extends AbstractRecommendDoctorNewEventRecordFactory implements BusinessEventRecordFactory {

    private RecommendTraceMqMsg recommendTraceMqMsg;

    private IAdAssistantFeignClient adAssistantFeignClient;

    private IMedicationRecomDao medicationRecomDao;

    private IRecomAuditLogDao recomAuditLogDao;

    private IDrHealthPrescriptionDao healthPrescriptionDao;

    private IPrescriptionInstanceRelationService instanceRelationService;

    private IDrHealthPrescriptionDetailDao drHealthPrescriptionDetailDao;

    private IPrescriptionInstanceMedicationPolicyService prescriptionInstanceMedicationPolicyService;

    private IMedicationRecomDetailDao medicationRecomDetailDao;

    private IMedicationRecomDiagnosisDao medicationRecomDiagnosisDao;


    public RecommendDoctorNewEventRecordFactory(RecommendTraceMqMsg recommendTraceMqMsg, IAdAssistantFeignClient adAssistantFeignClient,
                                                IMedicationRecomDao medicationRecomDao, IRecomAuditLogDao recomAuditLogDao,
                                                IDrHealthPrescriptionDao healthPrescriptionDao, IPrescriptionInstanceRelationService instanceRelationService,
                                                IDrHealthPrescriptionDetailDao drHealthPrescriptionDetailDao, IPrescriptionInstanceMedicationPolicyService prescriptionInstanceMedicationPolicyService,
                                                IMedicationRecomDetailDao medicationRecomDetailDao, IMedicationRecomDiagnosisDao medicationRecomDiagnosisDao) {
        this.recommendTraceMqMsg = recommendTraceMqMsg;
        this.adAssistantFeignClient = adAssistantFeignClient;
        this.medicationRecomDao = medicationRecomDao;
        this.recomAuditLogDao = recomAuditLogDao;
        this.healthPrescriptionDao = healthPrescriptionDao;
        this.instanceRelationService = instanceRelationService;
        this.drHealthPrescriptionDetailDao = drHealthPrescriptionDetailDao;
        this.prescriptionInstanceMedicationPolicyService = prescriptionInstanceMedicationPolicyService;
        this.medicationRecomDetailDao = medicationRecomDetailDao;
        this.medicationRecomDiagnosisDao = medicationRecomDiagnosisDao;
    }

    /**
     * 根据事件类型生成工单相关的埋点事件记录
     */
    @Override
    public List<BusinessEventRecordAddRequest> buildEventRecord(BaseEvent baseEvent) {
        List<BusinessEventRecordAddRequest> businessEventRecordAddRequests = new ArrayList<>();

        // 处理健康辅助方 批量  参数传的是recommendIds
        handleHealthRecommendTrace(businessEventRecordAddRequests);

        // 处理处方类型  参数传的是recommendId 单个处理
        handleRecommendTrace(businessEventRecordAddRequests);

        log.info("构建埋点参数结果: recommendTraceMqMsg={},businessEventRecordAddRequests={}", recommendTraceMqMsg, businessEventRecordAddRequests);
        return businessEventRecordAddRequests;
    }

    private void handleHealthRecommendTrace(List<BusinessEventRecordAddRequest> businessEventRecordAddRequests) {
        if (EventTraceConstant.BUSINESS_TYPE_HEALTH_PRESCRIPTION.equals(recommendTraceMqMsg.getRecommendType())) {
            if (CollectionUtil.isEmpty(recommendTraceMqMsg.getRecommendIds())) {
                log.error("处理健康辅助方新建埋点参数为空,recommendIds为空");
                return;
            }
            for (Long healthRecommendId : recommendTraceMqMsg.getRecommendIds()) {
                handleHealthPrescriptionNewTrace(healthRecommendId, businessEventRecordAddRequests);
            }
        }
    }

    private void handleRecommendTrace(List<BusinessEventRecordAddRequest> businessEventRecordAddRequests) {
        try {
            if (EventTraceConstant.BUSINESS_TYPE_RECOMMEND.equals(recommendTraceMqMsg.getRecommendType())) {
                MedicationRecom recom = medicationRecomDao.getMedicationRecomById(recommendTraceMqMsg.getRecommendId());
                //处方实例关联查询  以及审核表查询
                PrescriptionInstanceRelation prescriptionInstanceRelation = instanceRelationService.queryByInstanceId(recommendTraceMqMsg.getRecommendId());
                RecomAuditLog recomAuditLog = recomAuditLogDao.findByRecomId(recommendTraceMqMsg.getRecommendId());
                BusinessEventRecordAddRequest request = new BusinessEventRecordAddRequest();
                request.setBusinessId(recom.getId().toString())
                        .setCorrelationId(StrUtil.EMPTY)
                        .setEventCategory(EventCategoryEnum.PRESCRIPTION.getCategory())
                        // 处方类型：健康辅助方和处方
                        .setBusinessType(EventTraceConstant.BUSINESS_TYPE_RECOMMEND)
                        .setEventContent(buildRecommendNewContent(recom, prescriptionInstanceRelation, recomAuditLog))
                        .setEventUser(recom.getUcDoctorId())
                        .setEventUserType(AccountTypeEnum.DOCTOR.getValue())
                        .setRemarks(StrUtil.EMPTY);
                // 作废处方
                if (EventTraceConstant.RECOMMEND_TRACE_TYPE_INVALID.equals(recommendTraceMqMsg.getRecommendEventType())){
                    request.setEventReason(EventTraceConstant.RECOMMEND_TRACE_REASON_INVALID_RECOMMEND);
                    request.setEventType(EventTraceConstant.RECOMMEND_TRACE_TYPE_INVALID);
                    request.setEventTime(LocalDateTimeUtil.now());
                }
                //开具处方
                if (EventTraceConstant.RECOMMEND_TRACE_TYPE_NEW.equals(recommendTraceMqMsg.getRecommendEventType())){
                    request.setEventReason(EventTraceConstant.RECOMMEND_TRACE_REASON_NEW_RECOMMEND);
                    request.setEventType(EventTraceConstant.RECOMMEND_TRACE_TYPE_NEW);
                    request.setEventTime(recom.getCreatedAt().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime());
                }
                businessEventRecordAddRequests.add(request);
            }
        } catch (Exception e) {
            log.error("处理开方埋点失败 handleRecommendNewTrace error recommendId={}", recommendTraceMqMsg.getRecommendId(), e);
            throw new BusinessException("处理开方埋点失败");
        }
    }

    private void handleHealthPrescriptionNewTrace(Long healthRecommendId, List<BusinessEventRecordAddRequest> businessEventRecordAddRequests) {
        try {
            DrHealthPrescription healthPrescription = healthPrescriptionDao.getHealthRecomById(healthRecommendId);
            BusinessEventRecordAddRequest request = new BusinessEventRecordAddRequest();
            request.setBusinessId(healthPrescription.getId().toString())
                    .setCorrelationId(StrUtil.EMPTY)
                    .setEventCategory(EventCategoryEnum.PRESCRIPTION.getCategory())
                    // 处方类型：健康辅助方和处方
                    .setBusinessType(EventTraceConstant.BUSINESS_TYPE_HEALTH_PRESCRIPTION)
                    .setEventContent(buildHealthPrescriptionNewContent(healthPrescription))
                    .setEventUser(healthPrescription.getUcDoctorId())
                    .setEventUserType(AccountTypeEnum.DOCTOR.getValue())
                    .setRemarks(StrUtil.EMPTY);
            // 作废处方
            if (EventTraceConstant.RECOMMEND_TRACE_TYPE_INVALID.equals(recommendTraceMqMsg.getRecommendEventType())){
                request.setEventReason(EventTraceConstant.RECOMMEND_TRACE_REASON_INVALID_HEALTH);
                request.setEventType(EventTraceConstant.RECOMMEND_TRACE_TYPE_INVALID);
                request.setEventTime(LocalDateTimeUtil.now());
            }
            //开具处方
            if (EventTraceConstant.RECOMMEND_TRACE_TYPE_NEW.equals(recommendTraceMqMsg.getRecommendEventType())){
                request.setEventReason(EventTraceConstant.RECOMMEND_TRACE_REASON_NEW_HEALTH);
                request.setEventType(EventTraceConstant.RECOMMEND_TRACE_TYPE_NEW);
                request.setEventTime(healthPrescription.getCreatedAt().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime());
            }
            businessEventRecordAddRequests.add(request);
        } catch (Exception e) {
            log.error("处理埋点失败 handleHealthPrescriptionNewTrace error healthRecommendId={}", healthRecommendId, e);
            throw new BusinessException("处理埋点失败");
        }
    }

    private String buildHealthPrescriptionNewContent(DrHealthPrescription healthPrescription) {
        List<EventUser> eventUsers = buildCommonEventUser(healthPrescription, adAssistantFeignClient);
        List<DrHealthPrescriptionDetail> healthPrescriptionDetails = drHealthPrescriptionDetailDao.findByPrescriptionId(healthPrescription.getId());
        List<PrescriptionInstanceMedicationPolicy> policyByInstanceIdAndType = prescriptionInstanceMedicationPolicyService.getPolicyByInstanceIdAndType(healthPrescription.getId(), 3);
        Map<String, String> map = new HashMap<>();
        map.put("eventUser", JSONArray.toJSONString(eventUsers));
        map.put("healthPrescription", JSON.toJSONString(healthPrescription));
        map.put("healthPrescriptionDetails", JSONArray.toJSONString(healthPrescriptionDetails));
        map.put("PrescriptionInstanceMedicationPolicy", JSONArray.toJSONString(policyByInstanceIdAndType));
        PrescriptionEventContent prescriptionEventContent = new PrescriptionEventContent();
        prescriptionEventContent.setContent(JSON.toJSONString(map));
        return JSON.toJSONString(prescriptionEventContent);
    }

    private String buildRecommendNewContent(MedicationRecom recom, PrescriptionInstanceRelation prescriptionInstanceRelation, RecomAuditLog recomAuditLog) {
        List<EventUser> eventUsers = buildCommonEventUser(recom, adAssistantFeignClient);

        List<MedicationRecomDetail> detailList = medicationRecomDetailDao.getDetailsByRecomId(recom.getId());
        List<DrMedicationRecomDiagnosis> diagnosisList = medicationRecomDiagnosisDao.getRecomDiagnosisByRecomId(recom.getId());
        List<PrescriptionInstanceMedicationPolicy> policyByInstanceIdAndType = prescriptionInstanceMedicationPolicyService.getPolicyByInstanceIdAndType(recom.getId(), recom.getRecomType());

        Map<String, String> map = new HashMap<>();
        map.put("eventUser", JSONArray.toJSONString(eventUsers));
        map.put("recommendBaseInfo", JSON.toJSONString(recom));
        map.put("recommendDetailInfo", JSONArray.toJSONString(detailList));
        map.put("recommendDiagnosisInfo", JSONArray.toJSONString(diagnosisList));
        map.put("prescriptionInstanceRelation", JSON.toJSONString(prescriptionInstanceRelation));
        map.put("recomAuditLog", JSON.toJSONString(recomAuditLog));
        map.put("PrescriptionInstanceMedicationPolicy", JSONArray.toJSONString(policyByInstanceIdAndType));
        PrescriptionEventContent prescriptionEventContent = new PrescriptionEventContent();
        prescriptionEventContent.setContent(JSON.toJSONString(map));
        return JSON.toJSONString(prescriptionEventContent);
    }


}
