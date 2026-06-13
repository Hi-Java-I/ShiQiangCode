package com.naiterui.ehp.bs.recommend.remote.plus;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.model.dto.CureReserveWorkOrderDTO;
import com.drstrong.health.common.dto.cure.CureHealthPreQueryDTO;
import com.drstrong.health.common.dto.cure.CureReserveHealthPreDTO;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.TreatmentServiceFeeSettingLogAddRequest;
import com.drstrong.health.common.request.TreatmentServiceFeeSettingLogRequest;
import com.drstrong.health.common.request.cure.CureChargeFeeRequest;
import com.drstrong.health.common.request.cure.CureReserveInfoRequest;
import com.drstrong.health.common.response.TreatmentServiceFeeSettingLogResponse;
import com.drstrong.health.common.response.cure.CureReserveInfoResponse;
import com.drstrong.health.common.vo.cure.CureConsultPatientDateVO;
import com.drstrong.health.common.vo.cure.CureConsultVO;
import com.drstrong.health.common.vo.cure.CureReserveDateVO;
import com.drstrong.health.common.vo.cure.DoctorConsultationFeeConfigVo;
import com.google.common.collect.Maps;
import com.naiterui.ehp.bs.recommend.dto.CureConsultDTO;
import com.naiterui.ehp.bs.recommend.remote.CureConsultFeignClient;
import com.naiterui.ehp.bs.recommend.vo.SimpleCureConsultVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@Slf4j
public class CureFeignPlus {

    @Resource
    private CureConsultFeignClient cureConsultFeignClient;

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

    public void insert(TreatmentServiceFeeSettingLogAddRequest request) {
        try {
            log.info("insert request:{}", JSONObject.toJSONString(request));
            cureConsultFeignClient.insert(request);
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

    public CureConsultVO selectCureByUcPatientIdUcDoctorIdV2(Long ucPatientId, Long ucDoctorId, Integer consultStatus) {
        try {
            log.info("selectCureByUcPatientIdUcDoctorIdV2 request: ucPatientId={}, ucDoctorId={}, consultStatus={}", ucPatientId, ucDoctorId, consultStatus);
            Result<CureConsultVO> result = cureConsultFeignClient.selectCureByUcPatientIdUcDoctorIdV2(ucPatientId, ucDoctorId, consultStatus);
            if (result != null && Objects.equals(result.getCode(), "0") && result.getData() != null) {
                return result.getData();
            } else {
                return null;
            }
        } catch (Exception e) {
            log.error("[cure服务调用异常:selectCureByUcPatientIdUcDoctorIdV2]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public CureReserveInfoResponse confirmSaveReserve(@RequestBody @Valid CureReserveInfoRequest cureReserveInfoRequest) {
        try {
            log.info("confirmSaveReserve request: cureReserveInfoRequest={}", cureReserveInfoRequest);
            Result<CureReserveInfoResponse> result = cureConsultFeignClient.confirmSaveReserve(cureReserveInfoRequest);
            log.info("confirmSaveReserve response: result={}", result);
            if (result != null && Objects.equals(result.getCode(), "0") && result.getData() != null) {
                return result.getData();
            } else {
                return null;
            }
        } catch (Exception e) {
            log.error("[cure服务调用异常:confirmSaveReserve]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public CureReserveInfoResponse saveReserve(@RequestBody CureReserveInfoRequest cureReserveInfoRequest) {
        try {
            log.info("saveReserve request: cureReserveInfoRequest={}", cureReserveInfoRequest);
            Result<CureReserveInfoResponse> result = cureConsultFeignClient.saveReserve(cureReserveInfoRequest);
            log.info("saveReserve response: result={}", result);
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

    public void invalidReserve(@RequestBody CureReserveInfoRequest cureReserveInfoRequest) {
        try {
            log.info("invalidReserve request: cureReserveInfoRequest={}", cureReserveInfoRequest);
            Result<Void> result = cureConsultFeignClient.invalidReserve(cureReserveInfoRequest);
            log.info("invalidReserve response: cureReserveInfoRequest={}, request={}", cureReserveInfoRequest, result);
        } catch (Exception e) {
            log.error("[cure服务调用异常:invalidReserve]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public List<CureReserveHealthPreDTO> selectCureReserveList(CureHealthPreQueryDTO cureHealthPreQueryDTO) {
        try {
            Result<List<CureReserveHealthPreDTO>> result = cureConsultFeignClient.selectCureReserveList(cureHealthPreQueryDTO);
            log.info("selectCureReserveList入参：{}  result={}", JSON.toJSONString(cureHealthPreQueryDTO), JSON.toJSONString(result));
            if (result != null && result.isSuccess() && result.getData() != null) {
                return result.getData();
            } else {
                return Collections.emptyList();
            }
        } catch (Exception e) {
            log.error("[cure服务调用异常:saveReserve]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public SimpleCureConsultVO startConsult(CureConsultDTO cureConsultDTO) {
        try {
            Result<SimpleCureConsultVO> result = cureConsultFeignClient.startConsult(cureConsultDTO);
            log.info("startConsult入参：{}  result={}", JSON.toJSONString(cureConsultDTO), JSON.toJSONString(result));
            if (result != null && result.isSuccess() && result.getData() != null) {
                return result.getData();
            } else {
                return null;
            }
        } catch (Exception e) {
            log.error("[cure服务调用异常:startConsult]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public CureReserveDateVO queryLimitAndDefaultDate(String reserveDate) {
        if (StrUtil.isEmpty(reserveDate)) {
            return null;
        }
        try {
            Result<CureReserveDateVO> result = cureConsultFeignClient.queryLimitAndDefaultDate(reserveDate);
            log.info("startConsult入参：{}  result={}", JSON.toJSONString(reserveDate), JSON.toJSONString(result));
            if (result != null && result.isSuccess() && result.getData() != null) {
                return result.getData();
            } else {
                return null;
            }
        } catch (Exception e) {
            log.error("[cure服务调用异常:queryLimitAndDefaultDate]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public CureConsultPatientDateVO getOnlyConsultRecently(Long ucPatientId, Long ucDoctorId) {
        try {
            Result<CureConsultPatientDateVO> result = cureConsultFeignClient.getOnlyConsultRecently(ucPatientId, ucDoctorId);
            if (result.isSuccess()) {
                return result.getData();
            }
            log.warn("CureFeignPlus.getOnlyConsultRecently，result：{}", JSONObject.toJSONString(result));
        } catch (Exception e) {
            log.error("CureFeignPlus.getOnlyConsultRecently", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
    }

    public DoctorConsultationFeeConfigVo getFeeConfig(Long ucDoctorId, Long ucPatientId) {
        try {
            Result<DoctorConsultationFeeConfigVo> result = cureConsultFeignClient.getFeeConfig(ucDoctorId, ucPatientId);
            if (result.isSuccess()) {
                return result.getData();
            }
            log.warn("CureFeignPlus.getFeeConfig，result：{}", JSONObject.toJSONString(result));
        } catch (Exception e) {
            log.error("CureFeignPlus.getFeeConfig", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return DoctorConsultationFeeConfigVo.builder().build();
    }

    public Map<Long, Integer> getDoctorFeeOrDefaultListByUcId(CureChargeFeeRequest request){
        log.info("CureFeignPlus.getDoctorFeeOrDefaultListByUcId, request: {}", request);
        try {
            Result<Map<Long, Integer>> mapResult = cureConsultFeignClient.getDoctorFeeOrDefaultListByUcId(request);
            log.info("CureFeignPlus.getDoctorFeeOrDefaultListByUcId, mapResult: {}", mapResult);
            if (mapResult.isSuccess()) {
                return mapResult.getData();
            }
        } catch (Exception e) {
            log.error("CureFeignPlus.getDoctorFeeOrDefaultListByUcId", e);
        }
        return Maps.newHashMap();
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

    public List<CureReserveWorkOrderDTO> getToConsultCureReservesByDoctorPatientAndDate(LocalDate localDate, Long ucDoctorId, Long ucPatientId) {
        try {
            Result<List<CureReserveWorkOrderDTO>> cureResult = cureConsultFeignClient.getToConsultCureReservesByDoctorPatientAndDate(ucDoctorId, ucPatientId, localDate);
            if (cureResult != null && Objects.equals(cureResult.getCode(), "0") && CollUtil.isNotEmpty(cureResult.getData())) {
                return cureResult.getData();
            } else {
                return new ArrayList<>();
            }
        } catch (Exception e) {
            log.error("[cure服务调用异常:getToConsultCureReservesByDoctorPatientAndDate]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }
}
