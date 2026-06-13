package com.drstrong.health.message.remote;

import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.DaDoctorAssistantFacade;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;
import com.drstrong.health.user.vo.patient.PatientIdCardVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author gujiadi@cnstrong.cn
 * @date 2023/6/12
 */
@Slf4j
@Component
public class UserRemotePlus {

    @Autowired
    private DaDoctorAssistantFacade daDoctorAssistantFacade;

    @Autowired
    private PatientFacade patientFacade;

    @Autowired
    private UcUserFacade ucUserFacade;

    @Autowired
    private DoctorFacade doctorFacade;

    public BsUserInfoVO selectAssistantByUcUserId(Long ucUserId) {
        try {
            Result<BsUserInfoVO> result = ucUserFacade.selectByUcUserId(ucUserId);
            if (result.isSuccess()) {
                if (result.getData() == null) {
                    throw new BusinessException("获取bd信息为空");
                }
                return result.getData();
            } else {
                log.error("[用户服务调用异常:ucUserFacade-selectByUcUserId] ucUserId:{},  result:{}", ucUserId, result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[用户服务调用异常:ucUserFacade-selectByUcUserId]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public List<DaDoctorAssistantVO> selectDoctorAssistantByUcUserIds(List<Long> ucUserId) {
        try {
            Result<List<DaDoctorAssistantVO>> result = daDoctorAssistantFacade.selectByUcUserIds(ucUserId);
            if (result.isSuccess()) {
                if (result.getData() == null) {
                    throw new BusinessException("获取健管信息为空");
                }
                return result.getData();
            } else {
                log.error("[用户服务调用异常:daDoctorAssistantFacade-selectByUcUserIds] ucUserId:{},  result:{}", ucUserId, result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[用户服务调用异常:daDoctorAssistantFacade-selectByUcUserIds]", e);
            throw new BusinessException(e.getMessage());
        }
    }


    public DaDoctorAssistantVO selectDoctorAssistantByUcUserId(Long ucUserId) {
        try {
            Result<DaDoctorAssistantVO> result = daDoctorAssistantFacade.selectByUcUserId(ucUserId);
            if (result.isSuccess()) {
                if (result.getData() == null) {
                    throw new BusinessException("获取健管信息为空");
                }
                return result.getData();
            } else {
                log.error("[用户服务调用异常:daDoctorAssistantFacade-selectByUcUserId] ucUserId:{},  result:{}", ucUserId, result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[用户服务调用异常:daDoctorAssistantFacade-selectByUcUserId]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public PatientVO selectPatientByUcUserId(Long ucUserId) {
        try {
            Result<PatientVO> result = patientFacade.selectByUcUserId(ucUserId);
            if (result.isSuccess()) {
                if (result.getData() == null) {
                    throw new BusinessException("获取患者信息为空");
                }
                return result.getData();
            } else {
                log.error("[用户服务调用异常:patientFacade-selectByUcUserId] ucUserId:{},  result:{}", ucUserId, result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[用户服务调用异常:patientFacade-selectByUcUserId]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public DoctorVO selectDoctorByUcUserId(Long ucUserId) {
        try {
            Result<DoctorVO> result = doctorFacade.selectByUcUserId(ucUserId);
            if (result.isSuccess()) {
                if (result.getData() == null) {
                    throw new BusinessException("获取医生信息为空");
                }
                return result.getData();
            } else {
                log.error("[用户服务调用异常:doctorFacade-selectByUcUserId] ucUserId:{},  result:{}", ucUserId, result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[用户服务调用异常:doctorFacade-selectByUcUserId]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public BsUserInfoVO selectByPhone(String phone) {
        try {
            Result<BsUserInfoVO> result = ucUserFacade.selectByPhone(phone);
            if (result != null && result.isSuccess()) {
                return result.getData();
            } else {
                log.error("[用户服务调用异常:ucUserFacade-selectByPhone] phone:{},  result:{}", phone, result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[用户服务调用异常:ucUserFacade-selectByPhone]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public List<PatientIdCardVO> getPatientInfoByPhones(List<String> phones) {
        log.info("[用户服务调用:ucUserFacade-selectByPhone] phones:{}", phones);
        try {
            Result<List<PatientIdCardVO>> result = patientFacade.getPatientInfoByPhones(phones);
            if (null != result && result.isSuccess()) {
                return result.getData();
            } else {
                log.error("[用户服务调用异常:ucUserFacade-selectByPhone] phones:{},  result:{}", phones, result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[用户服务调用异常:ucUserFacade-getPatientInfoByPhones]", e);
            return Lists.newArrayList();
        }
    }

    public PatientVO getPatientInfoByPhone(String phone) {
        log.info("[用户服务调用:ucUserFacade-getPatientInfoByPhone] phones:{}", phone);
        try {
            Result<PatientVO> result = patientFacade.selectPatientInfoByPhone(phone);
            if (null != result && result.isSuccess()) {
                return result.getData();
            } else {
                log.error("[用户服务调用异常:ucUserFacade-getPatientInfoByPhone] phones:{},  result:{}", phone, result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[用户服务调用异常:ucUserFacade-getPatientInfoByPhone]", e);
            return new PatientVO();
        }
    }

    public DoctorVO queryDoctorInfoByPhone(String phone) {
        try {
            Result<DoctorVO> result = doctorFacade.queryDoctorInfoByPhone(phone);
            if (result != null && result.isSuccess()) {
                return result.getData();
            } else {
                log.error("[用户服务调用异常:doctorFacade-queryDoctorInfoByPhone] phone:{},  result:{}", phone, result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[用户服务调用异常:doctorFacade-queryDoctorInfoByPhone]", e);
            throw new BusinessException(e.getMessage());
        }
    }
}
