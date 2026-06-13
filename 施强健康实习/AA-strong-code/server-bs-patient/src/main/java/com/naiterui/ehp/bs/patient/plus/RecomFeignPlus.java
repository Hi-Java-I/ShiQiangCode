package com.naiterui.ehp.bs.patient.plus;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.dto.recommend.MedicationRecommendDTO;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.PreWaitBuyAiAgentServiceMqMsg;
import com.drstrong.health.common.vo.AmrRelationPrescriptionVO;
import com.drstrong.health.common.vo.PrescriptionUnpaidBacklogVO;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.patient.feign.RecomFeginClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Optional;

@Component
@Slf4j
public class RecomFeignPlus {

    @Resource
    private RecomFeginClient recomFegin;

    public List<PrescriptionUnpaidBacklogVO.UnpaidPrescriptionDetail> getUnitePrescriptionDetail(List<String> prescriptionSnList) {
        log.info("RecomFeignPlus getUnitePrescriptionDetail start: prescriptionSns={}", prescriptionSnList);
        try {
            List<PrescriptionUnpaidBacklogVO.UnpaidPrescriptionDetail> result = recomFegin.getUnitePrescriptionDetail(prescriptionSnList);
            log.info("RecomFeignPlus getUnitePrescriptionDetail end: result={}", JSONObject.toJSONString(result));
            return Optional.ofNullable(result).orElse(Lists.newArrayList());
        } catch (Exception e) {
            log.error("[RECOMMEND服务调用异常:getUnitePrescriptionDetail]", e);
        }
        return Lists.newArrayList();
    }

    public List<AmrRelationPrescriptionVO> getAmrListByPrescriptionSns(List<String> prescriptionSns) {
        log.info("RecomFeignPlus getAmrListByPrescriptionSns start: prescriptionSns={}", prescriptionSns);
        try {
            List<AmrRelationPrescriptionVO> result = recomFegin.getAmrListByPrescriptionSns(prescriptionSns);
            log.info("RecomFeignPlus getAmrListByPrescriptionSns end: result={}", JSONObject.toJSONString(result));
            return Optional.ofNullable(result).orElse(Lists.newArrayList());
        } catch (Exception e) {
            log.error("[RECOMMEND服务调用异常:getAmrListByPrescriptionSns]", e);
        }
        return Lists.newArrayList();
    }

    public MedicationRecommendDTO selectMedicationRecommendRecently(Long ucPatientId, Long ucDoctorId) {
        Ensure.that(ucPatientId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(ucDoctorId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        try {
            log.info("查询最新的处方数据：患者ID:{}, 医生ID：{}", ucPatientId, ucDoctorId);
            MedicationRecommendDTO medicationRecommendDTOResult = recomFegin.selectMedicationRecommendRecentlyResponseVO(ucPatientId, ucDoctorId);
            log.info("查询最新的处方数据结果：result：{}", medicationRecommendDTOResult);
            return medicationRecommendDTOResult;
        } catch (Exception e) {
            log.error("查询最新的处方数据失败", e);
        }
        return null;
    }

    public void saveAiAgentAndMsgSendCommonService(PreWaitBuyAiAgentServiceMqMsg mqMsg) {
        try {
            log.info("patient服务调用saveAiAgentAndMsgSendCommonService入参,mqMsg:{}", JSONUtil.toJsonStr(mqMsg));
            Result<Void> result = recomFegin.saveAiAgentAndMsgSendCommonService(mqMsg);
            log.info("patient服务调用saveAiAgentAndMsgSendCommonService出参,result:{}", result);
        } catch (Exception e) {
            log.error("[patient服务调用异常:saveAiAgentAndMsgSendCommonService]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }
}
