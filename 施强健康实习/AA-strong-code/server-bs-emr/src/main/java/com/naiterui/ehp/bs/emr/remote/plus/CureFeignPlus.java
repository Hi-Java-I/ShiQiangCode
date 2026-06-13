package com.naiterui.ehp.bs.emr.remote.plus;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.dto.cure.CureReserveDTO;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.TreatmentServiceFeeSettingLogAddRequest;
import com.drstrong.health.common.request.TreatmentServiceFeeSettingLogRequest;
import com.drstrong.health.common.request.cure.*;
import com.drstrong.health.common.response.TreatmentServiceFeeSettingLogResponse;
import com.drstrong.health.common.response.cure.CureReserveInfoResponse;
import com.drstrong.health.common.response.cure.HospitalMedicalRecordResponse;
import com.drstrong.health.common.response.cure.ReserveSourceRelationResponse;
import com.drstrong.health.common.vo.cure.CureConsultVO;
import com.drstrong.health.common.vo.cure.DoctorConsultationFeeConfigVo;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.emr.remote.CureConsultFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Service
@Slf4j
public class CureFeignPlus {

    @Resource
    private CureConsultFeignClient cureConsultFeignClient;

    public CureReserveInfoResponse updateReserve(@RequestBody UpdateCureReserveInfoRequest updateCureReserveInfoRequest) {
        try {
            log.info("updateReserve request: updateCureReserveInfoRequest={}", updateCureReserveInfoRequest);
            Result<CureReserveInfoResponse> result = cureConsultFeignClient.updateReserve(updateCureReserveInfoRequest);
            if (result != null && Objects.equals(result.getCode(), "0") && result.getData() != null) {
                return result.getData();
            } else {
                return null;
            }
        } catch (Exception e) {
            log.error("[cure服务调用异常:updateReserve]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public CureReserveInfoResponse invalidAndCreatReserve(@RequestBody InvalidAndCreatReserveRequest invalidAndCreatReserveRequest) {
        try {
            log.info("invalidAndCreatReserve request: invalidAndCreatReserveRequest={}", invalidAndCreatReserveRequest);
            Result<CureReserveInfoResponse> result = cureConsultFeignClient.invalidAndCreatReserve(invalidAndCreatReserveRequest);
            if (result != null && Objects.equals(result.getCode(), "0") && result.getData() != null) {
                return result.getData();
            } else {
                return null;
            }
        } catch (Exception e) {
            log.error("[cure服务调用异常:invalidAndCreatReserve]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public CureReserveInfoResponse updateReserveAll(@RequestBody UpdateCureReserveInfoRequest request) {
        try {
            log.info("updateReserveAll request={}", request);
            Result<CureReserveInfoResponse> result = cureConsultFeignClient.updateReserveAll(request);
            if (result != null && Objects.equals(result.getCode(), "0") && result.getData() != null) {
                return result.getData();
            } else {
                return null;
            }
        } catch (Exception e) {
            log.error("[cure服务调用异常:invalidAndCreatReserve]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public CureReserveInfoResponse saveReserve(@RequestBody CureReserveInfoRequest cureReserveInfoRequest) {
        try {
            log.info("saveReserve request: cureReserveInfoRequest={}", cureReserveInfoRequest);
            Result<CureReserveInfoResponse> result = cureConsultFeignClient.saveReserve(cureReserveInfoRequest);
            if (result != null && Objects.equals(result.getCode(), "0") && result.getData() != null) {
                return result.getData();
            } else {
                return null;
            }
        } catch (Exception e) {
            log.error("[cure服务调用异常:saveReserve]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public TreatmentServiceFeeSettingLogResponse selectByCureId(TreatmentServiceFeeSettingLogRequest request) {
        try {
            log.info("selectByCureId request:{}", JSONObject.toJSONString(request));
            Result<TreatmentServiceFeeSettingLogResponse> result = cureConsultFeignClient.selectByCureId(request);
            if (result != null && Objects.equals(result.getCode(), "0") && result.getData() != null) {
                return result.getData();
            } else {
                return null;
            }
        } catch (Exception e) {
            log.error("[cure服务调用异常:selectById]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<TreatmentServiceFeeSettingLogResponse> queryTreatmentServiceFeeSettingLogs(TreatmentServiceFeeSettingLogRequest request) {
        try {
            log.info("queryTreatmentServiceFeeSettingLogs request:{}", JSONObject.toJSONString(request));
            Result<List<TreatmentServiceFeeSettingLogResponse>> result = cureConsultFeignClient.queryTreatmentServiceFeeSettingLogs(request);
            if (result != null && Objects.equals(result.getCode(), "0") && result.getData() != null) {
                return result.getData();
            } else {
                return Collections.emptyList();
            }
        } catch (Exception e) {
            log.error("[cure服务调用异常:selectById]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public void insert(TreatmentServiceFeeSettingLogAddRequest request) {
        try {
            log.info("selectByCureId request:{}", JSONObject.toJSONString(request));
            cureConsultFeignClient.insert(request);
        } catch (Exception e) {
            log.error("[cure服务调用异常:selectById]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }


    public CureConsultVO selectCureByUcPatientIdUcDoctorId(Long ucPatientId, Long ucDoctorId, Integer consultStatus) {
        try {
            log.info("selectCureByUcPatientIdUcDoctorId request: ucPatientId={}, ucDoctorId={}, consultStatus={}", ucPatientId, ucDoctorId, consultStatus);
            Result<CureConsultVO> result = cureConsultFeignClient.selectCureByUcPatientIdUcDoctorId(ucPatientId, ucDoctorId, consultStatus);
            if (result != null && Objects.equals(result.getCode(), "0") && result.getData() != null) {
                return result.getData();
            } else {
                return null;
            }
        } catch (Exception e) {
            log.error("[cure服务调用异常:selectCureByUcPatientIdUcDoctorId]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public CureReserveDTO getCureReserveDTOByBusinessTypeAndId(Integer businessType, String businessId) {
        try {
            Result<CureReserveDTO> result = cureConsultFeignClient.getCureReserveByBusinessTypeAndId(businessType, businessId);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            } else {
                return null;
            }
        } catch (Exception e) {
            log.error("[cure服务调用异常:getCureReserveDTOByBusinessTypeAndId]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public Boolean checkIfCombinedDate(Long ucPatientId, Long ucDoctorId, Date reserveDate) {
        try {
            if (reserveDate == null) {
                return Boolean.FALSE;
            }
            Result<Boolean> result = cureConsultFeignClient.checkIfCombinedDate(ucPatientId, ucDoctorId, reserveDate);
            log.info("判定当日该医患是否存在预约单result：{} ucPatientId：{} ucDoctorId：{} reserveDate：{}", JSONObject.toJSONString(result), ucPatientId, ucDoctorId, reserveDate);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            } else {
                return null;
            }
        } catch (Exception e) {
            log.error("[cure服务调用异常:checkIfCombinedDate]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public Boolean writeOffAndCancelCureReserve(CureReserveWriteOffAndCancelRequest request) {
        try {
            Result<Boolean> result = cureConsultFeignClient.writeOffAndCancelCureReserve(request);
            log.info("先核销再取消预约单逻辑request：{}", result);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            } else {
                return Boolean.FALSE;
            }
        } catch (Exception e) {
            log.error("[cure服务调用异常:writeOffAndCancelCureReserve]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<ReserveSourceRelationResponse> listReserveSourceRelation(List<String> businessIds) {
        log.info("批量查询预约单来源表,入参为:{}", JSONUtil.toJsonStr(businessIds));
        if (CollectionUtil.isEmpty(businessIds)) {
            return Lists.newArrayList();
        }
        try {
            Result<List<ReserveSourceRelationResponse>> listResult = cureConsultFeignClient.listReserveSourceRelation(businessIds);
            if (Objects.isNull(listResult) || !listResult.isSuccess()) {
                log.error("批量查询预约单来源表,远程接口返回失败,参数为:{},远程接口返回值为:{}", JSONUtil.toJsonStr(businessIds), listResult);
                return Lists.newArrayList();
            } else {
                return listResult.getData();
            }
        } catch (Exception e) {
            log.error("批量查询预约单来源表失败,参数为:{}", JSONUtil.toJsonStr(businessIds), e);
        }
        return Lists.newArrayList();
    }

    public List<CureReserveDTO> listByReserveIdListOrSnList(CureReserveOrderCommonRequest cureReserveOrderCommonRequest) {
        try {
            if (CollectionUtil.isEmpty(cureReserveOrderCommonRequest.getReserveIdList()) && CollectionUtil.isEmpty(cureReserveOrderCommonRequest.getReserveSnList())) {
                return Lists.newArrayList();
            }
            log.info("查询复诊预约单信息的入参为:{}", JSONUtil.toJsonStr(cureReserveOrderCommonRequest));
            Result<List<CureReserveDTO>> listResult = cureConsultFeignClient.listByReserveIdListOrSnList(cureReserveOrderCommonRequest);
            if (Objects.isNull(listResult) || !listResult.isSuccess()) {
                log.error("查询复诊预约单信息,远程接口返回失败,参数为:{},远程接口返回值为:{}", JSONUtil.toJsonStr(cureReserveOrderCommonRequest), listResult);
                return Lists.newArrayList();
            } else {
                return listResult.getData();
            }
        } catch (Exception e) {
            log.error("查询复诊预约单信息失败,参数为:{}", JSONUtil.toJsonStr(cureReserveOrderCommonRequest), e);
        }
        return Lists.newArrayList();
    }

    public List<CureReserveInfoResponse> getCureReserveByUcPatientIdAndUcDoctorId(Long ucPatientId, Long ucDoctorId) {
        try {
            Result<List<CureReserveInfoResponse>> result= cureConsultFeignClient.getCureReserveByUcPatientIdAndUcDoctorId(ucPatientId, ucDoctorId);
            log.info("根据医生和患者ucUserId查询待确定和待就诊的预约单result：{} ucPatientId：{} ucDoctorId：{}", JSONObject.toJSONString(result), ucPatientId, ucDoctorId);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            } else {
                return Lists.newArrayList();
            }
        } catch (Exception e) {
            log.error("[cure服务调用异常:checkIfCombinedDate]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<CureReserveInfoResponse> getCureReserveListByCreateAndDoctorPatient(List<CureReserveOrderRequireRequest> request) {
        try {
            Result<List<CureReserveInfoResponse>> result= cureConsultFeignClient.getCureReserveListByCreateAndDoctorPatient(request);
            log.info("根据开始、结束时间、医生、患者查询所有预约单result：{} request：{} ", JSONObject.toJSONString(result), request);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            } else {
                return Lists.newArrayList();
            }
        } catch (Exception e) {
            log.error("[cure服务调用异常:getCureReserveListByCreateAndDoctorPatient]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<HospitalMedicalRecordResponse> getOfficeMedicalRecord(HospitalMedicalRecordRequest request,Long hospitalId) {
        try {
            Result<List<HospitalMedicalRecordResponse>> result= cureConsultFeignClient.getOfficeMedicalRecord(request,hospitalId);
            log.info("调用cure远程接口，获取医院his数据result：{} request：{} ", JSONObject.toJSONString(result), request);
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            } else {
                return Lists.newArrayList();
            }
        } catch (Exception e) {
            log.error("[cure服务调用异常:getCureReserveListByCreateAndDoctorPatient]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<HospitalMedicalRecordResponse> getHospitalOfficeMedicalRecord(HospitalPatientMedicalRequest req) {
        try {
            Result<List<HospitalMedicalRecordResponse>> result= cureConsultFeignClient.getHospitalOfficeMedicalRecord(req);
            log.info("根据患者信息查病历request：{} result：{} ", req, JSONObject.toJSONString(result));
            if (result.isSuccess() && result.getData() != null) {
                return result.getData();
            } else {
                return Lists.newArrayList();
            }
        } catch (Exception e) {
            log.error("[cure服务调用异常:getHospitalOfficeMedicalRecord]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    /**
     * 获取医患的诊疗费配置失败
     *
     * @author liuqiuyi
     * @date 2025/8/20 13:52
     */
    public DoctorConsultationFeeConfigVo getFeeConfig(Long ucDoctorId, Long ucPatientId) {
        try {
            log.info("获取医患的诊疗费配置，ucDoctorId:{},ucPatientId:{}", ucDoctorId, ucPatientId);
            Result<DoctorConsultationFeeConfigVo> result = cureConsultFeignClient.getFeeConfig(ucDoctorId, ucPatientId);
            if (Objects.isNull(result) || !result.isSuccess()) {
                log.error("获取医患的诊疗费配置失败，返回值为:{}", JSONUtil.toJsonStr(result));
                return null;
            }
            return result.getData();
        } catch (Exception e) {
            log.error("[cure服务调用异常:getFeeConfig", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public CureReserveInfoResponse selectCureRecently(Long ucPatientId, Long ucDoctorId) {
        try {
            Result<CureReserveInfoResponse> result = cureConsultFeignClient.selectCureRecently(ucPatientId, ucDoctorId);
            log.info("selectCureRecently入参ucPatientId：{} ucDoctorId：{} result={}", ucPatientId, ucDoctorId, JSON.toJSONString(result));
            if (result != null && result.isSuccess() && result.getData() != null) {
                return result.getData();
            } else {
                return null;
            }
        } catch (Exception e) {
            log.error("[cure服务调用异常:selectCureRecently]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }
}
