package com.drstrong.health.assistant.remote;

import com.drstrong.health.assistant.feign.IEmrFeignClient;
import com.drstrong.health.assistant.model.response.DiseaseVO;
import com.drstrong.health.common.dto.emr.PatientDiseaseDTO;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.PatientDiseaseRequest;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Slf4j
@Component
public class EmrRemotePlus {

    @Autowired
    private IEmrFeignClient emrFeignClient;

    public List<PatientDiseaseDTO> getPatientGroupChatId(PatientDiseaseRequest patientDiseaseRequest) {
        try {
            ResponseVO<PatientDiseaseDTO> result = emrFeignClient.selectByPatientDiseaseRequest(patientDiseaseRequest);
            if (result != null && Objects.equals(result.getCode(), 0) && CollectionUtils.isNotEmpty(result.getData())) {
                return result.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[followup服务调用异常:selectFollowUpPlanFlowDTOByIdList]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public Integer getCureReserveStateByPatientDiseaseId(String patientDiseaseId) {
        try {
            Result<Integer> result = emrFeignClient.getCureReserveStateByPatientDiseaseId(patientDiseaseId);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            } else {
                return 0;
            }
        } catch (Exception e) {
            log.error("[emr服务调用异常:getCureReserveStateByPatientDiseaseId]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<PatientDiseaseDTO> selectByPatientDiseaseRequestV2(PatientDiseaseRequest patientDiseaseRequest) {
        try {
            log.info("emr服务调用selectByPatientDiseaseRequestV2入参：{}", patientDiseaseRequest);
            Result<List<PatientDiseaseDTO>> result = emrFeignClient.selectByPatientDiseaseRequestV2(patientDiseaseRequest);
            log.info("emr服务调用selectByPatientDiseaseRequestV2返回结果：{}", result);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            log.error("[emr服务调用异常:selectByPatientDiseaseRequestV2]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<PatientDiseaseDTO> selectSupplementSetCancelCure(LocalDateTime createTime) {
        try {
            Result<List<PatientDiseaseDTO>> result = emrFeignClient.selectSupplementSetCancelCure(createTime);
            log.info("emr服务调用selectSupplementSetCancelCure获取查询是否补充诊疗记录设置无需复诊返回结果：{}", result);
            if (result.isSuccess() && CollectionUtils.isNotEmpty(result.getData())) {
                return result.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            log.error("[emr服务调用异常:selectSupplementSetCancelCure]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public PatientDiseaseDTO selectSupplementRecently(Long ucPatientId, Long ucDoctorId) {
        try {
            log.info("emr服务调用selectSupplementRecently入参ucPatientId：{} ucDoctorId:{}", ucPatientId, ucDoctorId);
            Result<PatientDiseaseDTO> result = emrFeignClient.selectSupplementRecently(ucPatientId, ucDoctorId);
            log.info("emr服务调用selectSupplementRecently返回结果：{}", result);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            } else {
                return null;
            }
        } catch (Exception e) {
            log.error("[emr服务调用异常:selectSupplementRecently]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public PatientDiseaseDTO getPatientDiseaseById(String patientDiseaseId) {
        try {
            log.info("emr服务调用getPatientDiseaseById入参patientDiseaseId:{}", patientDiseaseId);
            Result<PatientDiseaseDTO> result = emrFeignClient.getPatientDiseaseById(patientDiseaseId);
            log.info("emr服务调用getPatientDiseaseById返回结果：{}", result);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            } else {
                return null;
            }
        } catch (Exception e) {
            log.error("[emr服务调用异常:getPatientDiseaseById]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    /**
     * 查询最近的线下病历
     */
    public DiseaseVO getRecentOfflineCase(Long ucDoctorId, Long ucPatientId) {
        try {
            log.info("emr服务调用getRecentOfflineCase入参：ucDoctorId:{}, ucPatientId:{}", ucDoctorId, ucPatientId);
            ResponseVO<DiseaseVO> result = emrFeignClient.getRecentOfflineCase(ucDoctorId, ucPatientId);
            if (result != null && Objects.equals(result.getCode(), 0) && CollectionUtils.isNotEmpty(result.getData())) {
                log.info("emr服务调用getRecentOfflineCase返回结果：{}", result);
                return result.getData().get(0);
            } else {
                return new DiseaseVO();
            }
        } catch (Exception e) {
            log.error("[emr服务调用异常:getRecentOfflineCase]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }
}
