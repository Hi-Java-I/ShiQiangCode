package com.naiterui.ehp.bs.doctor.remote.pro;

import cn.hutool.core.collection.CollUtil;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.vo.patient.PatientVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * @author liping
 * @since 2023/5/5
 */
@Component
@Slf4j
public class PatientFacadePlus {

    @Resource
    private PatientFacade patientFacade;

    public List<PatientVO> selectPatientListByUcUserIdList(List<Long> ucPatientIdList) {
        try {
            Result<List<PatientVO>> result = patientFacade.selectByUcUserIds(ucPatientIdList);
            if (result.isSuccess() && CollUtil.isNotEmpty(result.getData())) {
                return result.getData();
            } else {
                log.error("根据患者ucid集合：{}未查到患者", ucPatientIdList);
                throw new BusinessException(ResultStatus.PARAM_ERROR);
            }
        } catch (Exception e) {
            log.error("[用户服务调用异常:selectByUcUserIds]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }


    public List<PatientVO> selectPatientListByIdList(List<Long> patientIdList) {
        try {
            Result<List<PatientVO>> result = patientFacade.selectByPatientIds(patientIdList);
            if (result.isSuccess() && CollUtil.isNotEmpty(result.getData())) {
                return result.getData();
            } else {
                log.error("根据患者id集合：{}未查到患者", patientIdList);
                throw new BusinessException(ResultStatus.PARAM_ERROR);
            }
        } catch (Exception e) {
            log.error("[用户服务调用异常:selectByPatientIds]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public PatientVO selectPatientById(Long patientId) {
        try {
            Result<PatientVO> result = patientFacade.selectById(patientId);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            } else {
                log.error("根据患者id：{}未查到患者信息", patientId);
                throw new BusinessException(ResultStatus.PARAM_ERROR);
            }
        } catch (Exception e) {
            log.error("[用户服务调用异常:selectById]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public PatientVO selectByUcUserId(Long ucUserId) {
        try {
            Result<PatientVO> result = patientFacade.selectByUcUserId(ucUserId);
            log.info("patientFacade.selectByUcUserId, ucUserId:{}, result:{}", ucUserId, result);
            if (result.isSuccess() && Objects.nonNull(result.getData())) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("patientFacade.selectByUcUserId，e:", e);
        }
        throw new BusinessException(ResultStatus.PARAM_ERROR);
    }

}
