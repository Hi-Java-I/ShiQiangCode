package com.drstrong.health.assistant.feign.pro;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.assistant.feign.IRecomRemoteFeignClient;
import com.drstrong.health.common.dto.prescription.HealthPrescirptUnCureDTO;
import com.drstrong.health.common.dto.recommend.MedicationRecommendDTO;
import com.drstrong.health.common.dto.recommend.MedicationRequireDTO;
import com.drstrong.health.common.dto.recommend.PrescriptionEffectivenessDTO;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.PreWaitBuyAiAgentServiceMqMsg;
import com.drstrong.health.common.request.prescription.DetermineEffectivenessReq;
import com.drstrong.health.common.request.prescription.RecomQueryRequest;
import com.drstrong.health.common.request.PrescriptionEffectivenessRequest;
import com.drstrong.health.common.request.WorkOrderPerformanceRequest;
import com.drstrong.health.common.response.prescription.PrescriptionInstanceRelationResponse;
import com.drstrong.health.common.vo.DoctorPatientBuyStateVO;
import com.drstrong.health.common.vo.prescription.PrescriptionRecomVO;
import com.drstrong.health.common.vo.recom.SimpleRecomVO;
import com.drstrong.health.order.model.old.MedicationRecom;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomBO;
import com.naiterui.ehp.bp.bo.recommend.MedicationRequireBO;
import com.naiterui.ehp.bp.domain.medicationPlan.PatientMedicationSchedule;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestParam;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * @author liping
 * @since 2023/8/25
 */
@Component
@Slf4j
public class RecomFeignPlus {

    @Resource
    private IRecomRemoteFeignClient recomRemoteFeignClient;

    public List<SimpleRecomVO> getRecomByUcDoctorIdAndUcPatientIdAndTime(Long ucDoctorId, Long ucPatientId, LocalDateTime timeFrom, LocalDateTime timeTo) {
        try {
            Result<List<SimpleRecomVO>> result = recomRemoteFeignClient.getRecomByUcDoctorIdAndUcPatientIdAndTime(ucDoctorId, ucPatientId, timeFrom, timeTo);
            if (result != null && Objects.equals(result.getCode(), "0") && CollectionUtils.isNotEmpty(result.getData())) {
                return result.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            log.error("[recommend服务调用异常:getRecomByUcDoctorIdAndUcPatientIdAndTime]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<MedicationRecommendDTO> getRecomDTOByUcDoctorIdAndUcPatientIdAndTime(Long ucDoctorId, Long ucPatientId, LocalDateTime timeFrom, LocalDateTime timeTo) {
        try {
            Result<List<MedicationRecommendDTO>> result = recomRemoteFeignClient.getRecomDTOByUcDoctorIdAndUcPatientIdAndTime(ucDoctorId, ucPatientId, timeFrom, timeTo);
            if (result != null && Objects.equals(result.getCode(), "0") && CollectionUtils.isNotEmpty(result.getData())) {
                return result.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            log.error("[recommend服务调用异常:getRecomDTOByUcDoctorIdAndUcPatientIdAndTime]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<Long> getNewDoctorIdListByLocalDate(LocalDate localDate) {
        try {
            CommonResponse<List<Long>> response = recomRemoteFeignClient.getNewDoctorIdListByLocalDate(localDate);
            if (response != null && response.isSuccess() && CollUtil.isNotEmpty(response.getData())) {
                return response.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            log.error("[recommend服务调用异常:getNewDoctorIdListByLocalDate]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }


    public List<MedicationRequireDTO> selectMedicationRequireDTOByWorkOrderPerformanceRequest(WorkOrderPerformanceRequest request) {
        try {
            Result<List<MedicationRequireDTO>> result = recomRemoteFeignClient.selectMedicationRequireDTOByWorkOrderPerformanceRequest(request);
            if (result != null && Objects.equals(result.getCode(), "0") && CollectionUtils.isNotEmpty(result.getData())) {
                return result.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            log.error("[recommend服务调用异常:selectMedicationRequireDTOByWorkOrderPerformanceRequest]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    /**
     * 获取复诊预约的用药周期
     *
     * @return
     */
    public List<PatientMedicationSchedule> getFollowUpRemindSchedule() {
        try {
            Result<List<PatientMedicationSchedule>> recomResponseVo = recomRemoteFeignClient.getFollowUpRemindSchedule();
            if (recomResponseVo != null && Objects.equals(recomResponseVo.getCode(), "0") && CollectionUtils.isNotEmpty(recomResponseVo.getData())) {
                return recomResponseVo.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            log.error("[recommend服务调用异常:getFollowUpRemindSchedule]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    /**
     * 获取未来3天未判定的用药计划
     *
     * @return
     */
    public List<PatientMedicationSchedule> getFutureNotJudgeSchedule() {
        try {
            Result<List<PatientMedicationSchedule>> recomResponseVo = recomRemoteFeignClient.getFutureNotJudgeSchedule();
            if (recomResponseVo != null && Objects.equals(recomResponseVo.getCode(), "0") && CollectionUtils.isNotEmpty(recomResponseVo.getData())) {
                return recomResponseVo.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            log.error("[recommend服务调用异常:getFollowUpRemindSchedule]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    /**
     * 根据患者id集合获取昨天的续方申请单
     *
     * @param patientIdSet
     * @return
     */
    public List<MedicationRequireBO> getYesterdayMedicationRequires(Set<Long> patientIdSet) {
        try {
            Result<List<MedicationRequireBO>> recomResponseVo = recomRemoteFeignClient.getYesterdayMedicationRequires(patientIdSet);
            if (recomResponseVo != null && Objects.equals(recomResponseVo.getCode(), "0") && CollectionUtils.isNotEmpty(recomResponseVo.getData())) {
                return recomResponseVo.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            log.error("[recommend服务调用异常:getNewDoctorIdListByLocalDate]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    /**
     * 根据患者id集合获取昨天的续方申请单
     *
     * @param offlineCaseId
     * @return
     */
    public Boolean checkEffectiveMedicationScheduleStatusByOfflineCaseId(String offlineCaseId) {
        try {
            Result<Boolean> result = recomRemoteFeignClient.checkEffectiveAndNotExpiredMedicationScheduleStatusByOfflineCaseId(offlineCaseId);
            if (result != null && Objects.equals(result.getCode(), "0") && result.getData() != null) {
                return result.getData();
            } else {
                return Boolean.FALSE;
            }
        } catch (Exception e) {
            log.error("[recommend服务调用异常:checkEffectiveMedicationScheduleStatusByOfflineCaseId]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }


    public List<PrescriptionEffectivenessDTO> selectPrescriptionEffectivenessDTOByFollowUpPlanIdList(List<Long> followUpPlanIdList) {
        try {
            Result<List<PrescriptionEffectivenessDTO>> result = recomRemoteFeignClient.selectPrescriptionEffectivenessDTOByFollowUpPlanIdList(followUpPlanIdList);
            if (result != null && Objects.equals(result.getCode(), "0") && CollectionUtils.isNotEmpty(result.getData())) {
                return result.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            log.error("[recommend服务调用异常:selectPrescriptionEffectivenessDTOByFollowUpPlanIdList]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }


    /**
     * 通过工单信息续方申请查询
     */
    public List<PrescriptionEffectivenessDTO> selectPrescriptionEffectivenessDTOByPrescriptionEffectivenessRequest(PrescriptionEffectivenessRequest request) {
        try {
            Result<List<PrescriptionEffectivenessDTO>> result = recomRemoteFeignClient.selectPrescriptionEffectivenessDTOByPrescriptionEffectivenessRequest(request);
            if (result != null && Objects.equals(result.getCode(), "0") && CollectionUtils.isNotEmpty(result.getData())) {
                return result.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            log.error("[recommend服务调用异常:selectPrescriptionEffectivenessDTOByPrescriptionEffectivenessRequest]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public MedicationRecomBO getRecomVOBySerialNumberList(String number) {
        List<MedicationRecomBO> result = getRecomVOBySerialNumberList(Collections.singletonList(number));
        if (CollUtil.isNotEmpty(result)) {
            return result.get(0);
        } else {
            return null;
        }
    }

    public List<MedicationRecomBO> getRecomVOBySerialNumberList(List<String> request) {
        try {
            ResponseVO<MedicationRecomBO> result = recomRemoteFeignClient.getRecomVOBySerialNumberList(request);
            if (result != null && Objects.equals(result.getCode(), 0) && CollectionUtils.isNotEmpty(result.getData())) {
                return result.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            log.error("[recommend服务调用异常:getRecomVOBySerialNumberList]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public Integer getRecomStatus(Long recomId) {
        try {
            Result<Integer> result = recomRemoteFeignClient.getRecomStatus(recomId);
            if (result != null && Objects.equals(result.getCode(), "0")) {
                return result.getData();
            } else {
                log.error("[recommend服务调用失败:getRecomStatus]  result:{}", result);
                return -1;
            }
        } catch (Exception e) {
            log.error("[recommend服务调用异常:getRecomStatus]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<MedicationRecommendDTO> getRecomDTOByRequest(RecomQueryRequest request) {
        try {
            log.info("recommend服务调用getRecomDTOByRequest入参：{}", request);
            Result<List<MedicationRecommendDTO>> result = recomRemoteFeignClient.getRecomDTOByRequest(request);
            log.info("recommend服务调用getRecomDTOByRequest返回结果：{}", result);
            if (result != null && result.isSuccess()) {
                return result.getData();
            } else {
                log.error("[recommend服务调用失败:getRecomDTOByRequest]  result:{}", result);
            }
        } catch (Exception e) {
            log.error("[recommend服务调用异常:getRecomDTOByRequest]", e);
        }
        return new ArrayList<>();
    }

    public List<Long> filterInvalidRecommend(List<Long> recomIds) {
        try {
            log.info("recommend服务调用filterInvalidRecommend入参：{}", recomIds);
            Result<List<Long>> result = recomRemoteFeignClient.filterInvalidRecommend(recomIds);
            log.info("recommend服务调用filterInvalidRecommend返回结果：{}", result);
            if (result != null && result.isSuccess()) {
                return result.getData();
            } else {
                log.error("[recommend服务调用失败:filterInvalidRecommend]  result:{}", result);
            }
        } catch (Exception e) {
            log.error("[recommend服务调用异常:filterInvalidRecommend]", e);
        }
        return new ArrayList<>();
    }

    public PrescriptionRecomVO getPrescriptionRecomById(Long prescriptionRecomId) {
        try {
            Result<PrescriptionRecomVO> result = recomRemoteFeignClient.getPrescriptionRecomById(prescriptionRecomId);
            if (result.isSuccess() && ObjectUtil.isNotNull(result.getData())) {
                return result.getData();
            } else {
                log.error("查询推荐处方详情异常,result:{}", result);
            }
        } catch (Exception e) {
            log.error("[recommend服务调用异常:getPrescriptionRecomById]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return null;
    }

    public List<MedicationRecommendDTO> selectConsultSetCancelCure(LocalDateTime createTime) {
        try {
            Result<List<MedicationRecommendDTO>> result = recomRemoteFeignClient.selectConsultSetCancelCure(createTime);
            log.info("recommend服务调用selectConsultSetCancelCure获取查询是否开方设置无需复诊返回结果：{}", result);
            if (result.isSuccess() && CollectionUtils.isNotEmpty(result.getData())) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("[recommend服务调用异常:selectConsultSetCancelCure]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return new ArrayList<>();
    }

    public MedicationRecommendDTO selectMedicationRecommendRecently(Long ucPatientId, Long ucDoctorId) {
        try {
            Result<MedicationRecommendDTO> result = recomRemoteFeignClient.selectMedicationRecommendRecently(ucPatientId, ucDoctorId);
            log.info("recommend服务调用selectMedicationRecommendRecently返回结果：{}", result);
            if (result.isSuccess() && ObjectUtil.isNotNull(result.getData())) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("[recommend服务调用异常:selectMedicationRecommendRecently]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return null;
    }

    public Date queryMedicationEndTimeByMedicationScheduleId(Long medicationScheduleId) {
        try {
            log.info("recommend服务调用queryMedicationEndTimeByMedicationScheduleId入参：{}", medicationScheduleId);
            Result<Date> dateResult = recomRemoteFeignClient.queryMedicationEndTimeByMedicationScheduleId(medicationScheduleId);
            log.info("recommend服务调用queryMedicationEndTimeByMedicationScheduleId返回结果：{}", JSON.toJSONString(dateResult));
            if (dateResult.isSuccess() && ObjectUtil.isNotNull(dateResult.getData())) {
                return dateResult.getData();
            }
        } catch (Exception e) {
            log.error("[recommend服务调用异常:queryMedicationEndTimeByMedicationScheduleId]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return null;
    }

    public List<MedicationRecom> getBySerialNumbers(Set<String> serialNumbers) {
        try {
            Result<List<MedicationRecom>> result = recomRemoteFeignClient.getBySerialNumbers(serialNumbers);
            if (result.isSuccess() && CollectionUtils.isNotEmpty(result.getData())) {
                return result.getData();
            } else {
                log.error("查询处方详情异常,result:{}", result);
            }
        } catch (Exception e) {
            log.error("[recommend服务调用异常:getBySerialNumbers]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
    }

    public void determineOrUpdateEffectiveness(DetermineEffectivenessReq req) {
        try {
            CommonResponse<Void> result = recomRemoteFeignClient.determineOrUpdateEffectiveness(req);
            if (result != null && Objects.equals(result.getCode(), 0)) {
                return;
            } else {
                log.error("处方判定异常,result:{}", result);
            }
        } catch (Exception e) {
            log.error("[recommend服务调用异常:determineOrUpdateEffectiveness]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
    }

    public Boolean systemDetermining(DetermineEffectivenessReq req) {
        try {
            CommonResponse<Boolean> result = recomRemoteFeignClient.systemDetermining(req);
            if (result != null && Objects.equals(result.getCode(), 0)) {
                return result.getData();
            } else {
                log.error("处方判定异常,result:{}", result);
            }
        } catch (Exception e) {
            log.error("[recommend服务调用异常:determineOrUpdateEffectiveness]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
    }

    public List<HealthPrescirptUnCureDTO> selectOnlyHealthSetCancelCure(LocalDateTime createTime) {
        try {
            Result<List<HealthPrescirptUnCureDTO>> result = recomRemoteFeignClient.selectOnlyHealthSetCancelCure(createTime);
            log.info("recommend服务调用selectOnlyHealthSetCancelCure获取查询单开健康辅助方无需复诊返回结果入参：{}，返回：{}", createTime, result);
            if (result.isSuccess() && CollectionUtils.isNotEmpty(result.getData())) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("[recommend服务调用异常:selectOnlyHealthSetCancelCure]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return new ArrayList<>();
    }

    public HealthPrescirptUnCureDTO selectHealthRecommendRecently(Long ucPatientId, Long ucDoctorId) {
        try {
            Result<HealthPrescirptUnCureDTO> result = recomRemoteFeignClient.selectHealthRecommendRecently(ucPatientId, ucDoctorId);
            log.info("recommend服务调用selectHealthRecommendRecently入参：ucPatientId：{}，ucDoctorId：{}返回结果：{}", ucPatientId, ucDoctorId, JSON.toJSONString(result));
            if (result.isSuccess() && ObjectUtil.isNotNull(result.getData())) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("[recommend服务调用异常:selectHealthRecommendRecently]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return null;
    }

    /**
     * 失效预病历
     *
     * @param id
     */
    public void loseEfficacyAdvanceMedicalRecordById(Long id) {
        try {
            recomRemoteFeignClient.loseEfficacyAdvanceMedicalRecordById(id);
            log.info("recommend服务调用loseEfficacyAdvanceMedicalRecordById入参,id:{}", id);
        } catch (Exception e) {
            log.error("[recommend服务调用异常:loseEfficacyAdvanceMedicalRecordById]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public Integer getAdvanceMedicalRecordTypeById(Long id) {
        try {
            log.info("recommend服务调用getAdvanceMedicalRecordTypeById入参,id:{}", id);
            Result<Integer> result = recomRemoteFeignClient.getAdvanceMedicalRecordTypeById(id);
            if (result.isSuccess() && Objects.nonNull(result.getData())) {
                return result.getData();
            }
            return null;
        } catch (Exception e) {
            log.error("[recommend服务调用异常:getAdvanceMedicalRecordTypeById]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<PrescriptionInstanceRelationResponse> listByParentSn(Set<String> parentInstanceSnList){
        try {
            log.info("recommend服务调用listByParentSn入参,parentInstanceSnList:{}", parentInstanceSnList);
            Result<List<PrescriptionInstanceRelationResponse>> result = recomRemoteFeignClient.listByParentSn(parentInstanceSnList);
            if (result.isSuccess() && CollectionUtils.isNotEmpty(result.getData())) {
                return result.getData();
            }
            return Lists.newArrayList();
        } catch (Exception e) {
            log.error("[recommend服务调用异常:listByParentSn]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<MedicationRequireDTO> listRequireByIds(List<Long> idList){
        try {
            log.info("recommend服务调用listRequireByIds入参,idList:{}", idList);
            Result<List<MedicationRequireDTO>> result = recomRemoteFeignClient.listRequireByIds(idList);
            if (result.isSuccess() && CollectionUtils.isNotEmpty(result.getData())) {
                return result.getData();
            }
            return Lists.newArrayList();
        } catch (Exception e) {
            log.error("[recommend服务调用异常:listRequireByIds]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<String> getWaitBuyParentSnByUcDoctorIdAndUcPatientId(Long ucPatientId, Long ucDoctorId) {
        try {
            log.info("recommend服务调用getWaitBuyParentSnByUcDoctorIdAndUcPatientId入参,ucPatientId:{},ucDoctorId:{}", ucPatientId, ucDoctorId);
            Result<List<String>> result = recomRemoteFeignClient.getWaitBuyParentSnByUcDoctorIdAndUcPatientId(ucPatientId, ucDoctorId);
            if (result.isSuccess() && Objects.nonNull(result.getData())) {
                return result.getData();
            }
            return Collections.emptyList();
        } catch (Exception e) {
            log.error("[recommend服务调用异常:getWaitBuyParentSnByUcDoctorIdAndUcPatientId]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public void stopPreWaitBuyAiAgentService(PreWaitBuyAiAgentServiceMqMsg mqMsg) {
        try {
            log.info("recommend服务调用stopPreWaitBuyAiAgentService入参,mqMsg:{}", JSONUtil.toJsonStr(mqMsg));
            Result<Void> result = recomRemoteFeignClient.stopPreWaitBuyAiAgentService(mqMsg);
            if (!result.isSuccess()) {
                log.error("[recommend服务调用失败:stopPreWaitBuyAiAgentService],{}", JSONUtil.toJsonStr(result));
            }
        } catch (Exception e) {
            log.error("[recommend服务调用异常:stopPreWaitBuyAiAgentService]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public void saveAiAgentAndMsgSendCommonService(PreWaitBuyAiAgentServiceMqMsg mqMsg) {
        try {
            log.info("recommend服务调用saveAiAgentAndMsgSendCommonService入参,mqMsg:{}", JSONUtil.toJsonStr(mqMsg));
            Result<Void> result = recomRemoteFeignClient.saveAiAgentAndMsgSendCommonService(mqMsg);
            if (!result.isSuccess()) {
                log.error("[recommend服务调用失败:saveAiAgentAndMsgSendCommonService],{}", JSONUtil.toJsonStr(result));
            }
        } catch (Exception e) {
            log.error("[recommend服务调用异常:saveAiAgentAndMsgSendCommonService]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }


    public List<DoctorPatientBuyStateVO> intentMedicationBuyState(){
        try {
            log.info("recommend服务调用intentMedicationBuyState开始");
            Result<List<DoctorPatientBuyStateVO>> result = recomRemoteFeignClient.intentMedicationBuyState();
            if (result.isSuccess() && CollectionUtils.isNotEmpty(result.getData())) {
                return result.getData();
            }
            return Lists.newArrayList();
        } catch (Exception e) {
            log.error("[recommend服务调用异常:intentMedicationBuyState]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }
}
