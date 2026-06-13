package com.naiterui.ehp.bs.doctor.fegin.plus;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import cn.strong.common.base.Result;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.dto.cure.HospitalBranchInfoDTO;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.request.cure.CureChargeFeeRequest;
import com.drstrong.health.common.request.cure.HospitalClinicScheduleRequest;
import com.drstrong.health.common.response.cure.CureConsultFeeResponse;
import com.drstrong.health.common.response.cure.CureConsultResponse;
import com.drstrong.health.common.response.cure.HospitalBranchInfoResponse;
import com.drstrong.health.common.response.cure.HospitalClinicScheduleResponse;
import com.drstrong.health.common.vo.cure.CureConsultPatientDateVO;
import com.naiterui.ehp.bs.doctor.fegin.CureFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @Author: zsy
 * @Date: 2024/12/7 17:20
 */
@Slf4j
@Component
public class CureFeignPlus {
    @Resource
    private CureFeignClient cureFeignClient;

    public List<HospitalClinicScheduleResponse> getClinicSchedule(HospitalClinicScheduleRequest req) {
        try {
            log.info("CureFeignPlus.getClinicSchedule，request：{}", JSONObject.toJSONString(req));
            Result<List<HospitalClinicScheduleResponse>> result = cureFeignClient.getClinicSchedule(req);
            if (result != null && result.getCode().equals(200)) {
                return result.getData();
            }
            log.warn("CureFeignPlus.getClinicSchedule，result：{}", JSONObject.toJSONString(result));
        } catch (Exception e) {
            log.error("CureFeignPlus.getClinicSchedule", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
    }

    public List<HospitalBranchInfoResponse> listHospitalBranchInfo(HospitalBranchInfoDTO dto) {
        try {
            log.info("CureFeignPlus.listHospitalBranchInfo，request：{}", JSONObject.toJSONString(dto));
            Result<List<HospitalBranchInfoResponse>> result = cureFeignClient.listHospitalBranchInfo(dto);
            if (result != null && result.getCode().equals(200)) {
                return result.getData();
            }
            log.warn("CureFeignPlus.listHospitalBranchInfo，result：{}", JSONObject.toJSONString(result));
        } catch (Exception e) {
            log.error("CureFeignPlus.listHospitalBranchInfo", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
    }

    public CureConsultPatientDateVO getOnlyConsultRecently(Long ucPatientId, Long ucDoctorId) {
        try {
            com.drstrong.health.common.model.Result<CureConsultPatientDateVO> result = cureFeignClient.getOnlyConsultRecently(ucPatientId, ucDoctorId);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            }
            log.warn("CureFeignPlus.getOnlyConsultRecently，result：{}", JSONObject.toJSONString(result));
        } catch (Exception e) {
            log.error("CureFeignPlus.getOnlyConsultRecently", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
    }

    public List<CureConsultResponse> getCureConsultByIds(List<Long> cureConsultIds) {
        try {
            if (CollectionUtil.isEmpty(cureConsultIds)) {
                return new ArrayList<>();
            }
            com.drstrong.health.common.model.Result<List<CureConsultResponse>> result = cureFeignClient.getCureConsultByIds(cureConsultIds);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            }
            log.warn("CureFeignPlus.getCureConsultByIds, cureConsultIds={}, result：{}", cureConsultIds, JSONObject.toJSONString(result));
        } catch (Exception e) {
            log.error("CureFeignPlus.getCureConsultByIds", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
    }

    public CureConsultResponse getCureConsultById(Long cureConsultId) {
        List<CureConsultResponse> cureConsultResponseList = getCureConsultByIds(CollectionUtil.newArrayList(cureConsultId));
        return CollectionUtil.isEmpty(cureConsultResponseList) ? null : cureConsultResponseList.get(0);
    }


    public List<CureConsultFeeResponse> queryConsultFeeConfigByUcDoctorId(CureChargeFeeRequest cureChargeFeeRequest) {
        log.info("CureFeignPlus.queryConsultFeeConfigByUcDoctorId, request：{}", JSONObject.toJSONString(cureChargeFeeRequest));
        try {
            if (CollectionUtil.isEmpty(cureChargeFeeRequest.getUcPatientIds()) && Objects.isNull(cureChargeFeeRequest.getUcPatientId())) {
                return new ArrayList<>();
            }
            com.drstrong.health.common.model.Result<List<CureConsultFeeResponse>> consultFeeConfigResult = cureFeignClient.queryConsultFeeConfigByUcDoctorId(cureChargeFeeRequest);
            if (Objects.nonNull(consultFeeConfigResult) && consultFeeConfigResult.isSuccess() && consultFeeConfigResult.getData() != null) {
                return consultFeeConfigResult.getData();
            }
            log.error("CureFeignPlus.queryConsultFeeConfigByUcDoctorId, param={}, result：{}", JSONUtil.toJsonStr(cureChargeFeeRequest), JSONObject.toJSONString(consultFeeConfigResult));
        } catch (Exception e) {
            log.error("CureFeignPlus.queryConsultFeeConfigByUcDoctorId an exception occurs in the call", e);
        }
        throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
    }

    public List<CureConsultFeeResponse> queryConsultFeeConfigByUcDoctorIdFindOne(CureChargeFeeRequest cureChargeFeeRequest) {
        log.info("CureFeignPlus.queryConsultFeeConfigByUcDoctorIdFindOne, request：{}", JSONObject.toJSONString(cureChargeFeeRequest));
        try {
            com.drstrong.health.common.model.Result<List<CureConsultFeeResponse>> consultFeeConfigResult = cureFeignClient.queryConsultFeeConfigByUcDoctorIdFindOne(cureChargeFeeRequest);
            if (Objects.nonNull(consultFeeConfigResult) && consultFeeConfigResult.isSuccess() && consultFeeConfigResult.getData() != null) {
                return consultFeeConfigResult.getData();
            }
            log.error("CureFeignPlus.queryConsultFeeConfigByUcDoctorIdFindOne, param={}, result：{}", JSONUtil.toJsonStr(cureChargeFeeRequest), JSONObject.toJSONString(consultFeeConfigResult));
        } catch (Exception e) {
            log.error("CureFeignPlus.queryConsultFeeConfigByUcDoctorIdFindOne an exception occurs in the call", e);
        }
        throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
    }
    /**
     * 初始化医生全局图文咨询费(新医生审核通过后执行该步骤)
     * <p/> 调用失败后不抛出异常,因为就算初始化失败也不影响医患问诊
     *
     * @author liuqiuyi
     * @date 2025/11/6 14:48
     */
    public void initGlobalConsultFee(Long ucDoctorId) {
        try {
            log.info("cureFeignClient.initGlobalConsultFee, ucDoctorId={}", ucDoctorId);
            com.drstrong.health.common.model.Result<Void> result = cureFeignClient.initGlobalConsultFee(ucDoctorId);
            if (Objects.isNull(result) || !result.isSuccess()) {
                log.warn("cureFeignClient.initGlobalConsultFee error result：{}", JSONObject.toJSONString(result));
            }
        } catch (Exception e) {
            log.error("CureFeignPlus.initGlobalConsultFee", e);
        }
    }
}
