package com.drstrong.health.cure.feign.pro;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.dto.cure.RevisitRemindInfoAndPatientInfoDTO;
import com.drstrong.health.common.dto.recommend.MedicationRecommendDTO;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.PreWaitBuyAiAgentServiceMqMsg;
import com.drstrong.health.common.response.prescription.PrescriptionInstanceRelationResponse;
import com.drstrong.health.common.vo.UniteStatusVO;
import com.drstrong.health.common.vo.prescription.UnitePrescriptionDetailVO;
import com.drstrong.health.common.vo.recom.SimpleRecomVO;
import com.drstrong.health.cure.feign.RecomFeign;
import com.drstrong.health.cure.vo.old.ResponseVO;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomBO;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomExtendBO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
@Slf4j
public class RecommendFeignPro {

    @Resource
    private RecomFeign recomFeign;

    public List<MedicationRecomBO> getRecomVOBySerialNumberList(List<String> request) {
        try {
            log.info("getRecomVOBySerialNumberList request:{}", JSONObject.toJSONString(request));
            ResponseVO<MedicationRecomBO> result = recomFeign.getRecomVOBySerialNumberList(request);
            if (result != null && Objects.equals(result.getCode(), 0) && CollectionUtils.isNotEmpty(result.getData())) {
                return result.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[recommend服务调用异常:getRecomVOBySerialNumberList]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<MedicationRecomExtendBO> listRecom(Set<Long> recomIds) {
        try {
            log.info("listRecom request:{}", JSONObject.toJSONString(recomIds));
            ResponseVO<MedicationRecomExtendBO> result = recomFeign.listRecom(recomIds);
            if (result != null && Objects.equals(result.getCode(), 0) && CollectionUtils.isNotEmpty(result.getData())) {
                return result.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[recommend服务调用异常:listRecom]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<Long> getRecomByOrderSn(String orderSn) {
        try {
            log.info("getRecomByOrderSn request orderSn:{}", orderSn);
            ResponseVO<Long> result = recomFeign.getRecomByOrderSn(orderSn);
            if (result != null && Objects.equals(result.getCode(), 0) && CollectionUtils.isNotEmpty(result.getData())) {
                return result.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[recommend服务调用异常:getRecomByOrderSn]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<SimpleRecomVO> getRecomByUcDoctorIdAndUcPatientIdAndTime(Long ucDoctorId, Long ucPatientId, LocalDateTime timeFrom, LocalDateTime timeTo) {
        try {
            Result<List<SimpleRecomVO>> result = recomFeign.getRecomByUcDoctorIdAndUcPatientIdAndTime(ucDoctorId, ucPatientId, timeFrom, timeTo);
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

    public List<MedicationRecommendDTO> getRecomListByUcUserIdAndDate(Long ucDoctorId, Long ucPatientId, LocalDateTime timeFrom, LocalDateTime timeTo) {
        try {
            Result<List<MedicationRecommendDTO>> result = recomFeign.getRecomDTOByUcDoctorIdAndUcPatientIdAndTime(ucDoctorId, ucPatientId, timeFrom, timeTo);
            log.info("[recommend服务调用getRecomListByUcUserIdAndDate返回结果:{}]", result);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            log.error("[recommend服务调用异常:getRecomListByUcUserIdAndDate]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public MedicationRecommendDTO getRecomDTOById(Long recomId) {
        try {
            Result<MedicationRecommendDTO> result = recomFeign.getRecomDTOById(recomId);
            log.info("[recommend服务调用getRecomDTOById返回结果:{}]", result);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            } else {
                return null;
            }
        } catch (Exception e) {
            log.error("[recommend服务调用异常:getRecomDTOById]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<PrescriptionInstanceRelationResponse> listByParentSn(Set<String> parentInstanceSnList) {
        try {
            Result<List<PrescriptionInstanceRelationResponse>> result = recomFeign.listByParentSn(parentInstanceSnList);
            log.info("[recommend服务调用listByParentSn返回结果:{}]", result);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            } else {
                return null;
            }
        } catch (Exception e) {
            log.error("[recommend服务调用异常:listByParentSn]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public void updateDataForPatientImproveInformation(RevisitRemindInfoAndPatientInfoDTO revisitRemindInfoAndPatientInfoDTO) {
        log.info("用药建议完善信息更新处方数据入参，updateDataForPatientImproveInformation:{}", revisitRemindInfoAndPatientInfoDTO);
        try {
            Result<Void> result = recomFeign.updateDataForPatientImproveInformation(revisitRemindInfoAndPatientInfoDTO);
            log.info("[recommend服务调用updateDataForPatientImproveInformation返回结果:{}]", result);
            if (ObjectUtil.isNull(result) || !result.isSuccess()) {
                throw new BusinessException("用药建议完善信息更新处方数据失败");
            }
        } catch (Exception e) {
            log.error("[recommend服务调用异常:updateDataForPatientImproveInformation]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public UnitePrescriptionDetailVO unitePrescriptionDetail(String prescriptionSn, Integer recommendType, Long instanceId) throws BusinessException {
        try {
            Result<UnitePrescriptionDetailVO> result = recomFeign.unitePrescriptionDetail(prescriptionSn, recommendType, instanceId);
            log.info("[recommend服务调用unitePrescriptionDetail返回结果:{}]", result);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            } else {
                return null;
            }
        } catch (Exception e) {
            log.error("[recommend服务调用异常:unitePrescriptionDetail]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public void preSaveReserveInfoForAdvice(String parentSn) {
        log.info("用药建议预保存预约单入参，parentSn:{}", parentSn);
        try {
            Result<Void> result = recomFeign.preSaveReserveInfoForAdvice(parentSn);
            log.info("[recommend服务调用preSaveReserveInfoForAdvice返回结果:{}]", result);
            if (ObjectUtil.isNull(result) || !result.isSuccess()) {
                throw new BusinessException("用用药建议预保存预约单失败");
            }
        } catch (Exception e) {
            log.error("[recommend服务调用异常:preSaveReserveInfoForAdvice]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public void saveAiAgentAndMsgSendCommonService(PreWaitBuyAiAgentServiceMqMsg mqMsg) {
        try {
            log.info("cure服务调用saveAiAgentAndMsgSendCommonService入参,mqMsg:{}", JSONUtil.toJsonStr(mqMsg));
            Result<Void> result = recomFeign.saveAiAgentAndMsgSendCommonService(mqMsg);
            if (!result.isSuccess()) {
                log.error("[cure服务调用失败:saveAiAgentAndMsgSendCommonService],{}", JSONUtil.toJsonStr(result));
            }
        } catch (Exception e) {
            log.error("[cure服务调用异常:saveAiAgentAndMsgSendCommonService]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public UniteStatusVO unitePrescriptionDetailCheck(String prescriptionSn, Integer source, Long ucUserId) {
        try {
            log.info("cure服务调用unitePrescriptionDetailCheck入参,prescriptionSn:{}, source={}, ucUserId={}", prescriptionSn, source, ucUserId);
            Result<UniteStatusVO> result = recomFeign.unitePrescriptionDetailCheck(prescriptionSn, source, ucUserId);
            log.info("[cure服务调用unitePrescriptionDetailCheck返回结果:{}]", result);
            if (!result.isSuccess()) {
                log.error("[cure服务调用失败:unitePrescriptionDetailCheck],{}", JSONUtil.toJsonStr(result));
            } else {
                log.info("[cure服务调用成功:unitePrescriptionDetailCheck],{}", JSONUtil.toJsonStr(result));
            }
            return result.getData();
        } catch (Exception e) {
            log.error("[cure服务调用异常:unitePrescriptionDetailCheck]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public Boolean getFollowUpDisplay(String prescriptionSn) {
        try {
            log.info("cure服务调用getFollowUpDisplay入参,prescriptionSn:{}", prescriptionSn);
            Result<Boolean> result = recomFeign.getFollowUpDisplay(prescriptionSn);
            log.info("[cure服务调用getFollowUpDisplay返回结果:{}]", result);
            if (!result.isSuccess()) {
                log.error("[cure服务调用失败:getFollowUpDisplay],{}", JSONUtil.toJsonStr(result));
            }
            return result.getData();
        } catch (Exception e) {
            log.error("[cure服务调用异常:getFollowUpDisplay]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }
}
