package com.drstrong.health.cure.feign.pro;

import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.finance.model.request.EffectiveScanBindingAndAuditRequest;
import com.drstrong.health.finance.model.request.EffectiveScanQueryRequest;
import com.drstrong.health.finance.model.response.EffectiveBusinessInfoResponse;
import com.drstrong.health.finance.model.response.EffectiveScanQueryResponse;
import com.drstrong.health.finance.remote.api.EffectiveScanRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

@Slf4j
@Component
public class FinanceFeignPlus {

    @Resource
    private EffectiveScanRemoteApi effectiveScanRemoteApi;

    public List<EffectiveScanQueryResponse> queryInvalidScanRecord(EffectiveScanQueryRequest request) {
        try {
            Result<List<EffectiveScanQueryResponse>> result = effectiveScanRemoteApi.queryInvalidScanRecord(request);
            if (result.isSuccess()) {
                return result.getData();
            } else {
                log.error("[FINANCE服务调用异常:effectiveScanRemoteApi-queryInvalidScanRecord] EffectiveScanQueryRequest :{},result:{}", request, result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[FINANCE服务调用异常:effectiveScanRemoteApi-queryInvalidScanRecord]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public Boolean existScanRecord(EffectiveScanQueryRequest request) {
        try {
            Result<Boolean> result = effectiveScanRemoteApi.existScanRecord(request);
            if (result.isSuccess()) {
                return result.getData();
            } else {
                log.error("[FINANCE服务调用异常:effectiveScanRemoteApi-existScanRecord] EffectiveScanQueryRequest :{},result:{}", request, result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[FINANCE服务调用异常:effectiveScanRemoteApi-existScanRecord]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public List<EffectiveBusinessInfoResponse> getEffectiveBusinessInfoByUcDoctorIdAndPatientId(Long ucDoctorId, Long ucPatientId) {
        try {
            Result<List<EffectiveBusinessInfoResponse>> result = effectiveScanRemoteApi.getEffectiveBusinessInfoByUcDoctorIdAndPatientId(ucPatientId, ucDoctorId);
            if (result.isSuccess()) {
                return result.getData();
            } else {
                log.error("[FINANCE服务调用异常:effectiveScanRemoteApi-getEffectiveBusinessInfoByUcDoctorIdAndPatientId:{},{},{}]", ucDoctorId, ucPatientId, result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[FINANCE服务调用异常:effectiveScanRemoteApi-getEffectiveBusinessInfoByUcDoctorIdAndPatientId]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public void scanBinding(EffectiveScanBindingAndAuditRequest request) {
        try {
            Result<Void> result = effectiveScanRemoteApi.scanBinding(request);
            if (!result.isSuccess()) {
                log.error("[FINANCE服务调用异常:effectiveScanRemoteApi-scanBinding:{},{}]", request, result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[FINANCE服务调用异常:effectiveScanRemoteApi-scanBinding]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public List<String> queryBusinessBinding(List<String> businessIdList) {
        try {
            Result<List<String>> result = effectiveScanRemoteApi.queryBusinessBinding(businessIdList);
            if (result.isSuccess()) {
                return result.getData();
            } else {
                log.error("[FINANCE服务调用异常:effectiveScanRemoteApi-queryBusinessBinding:{},{}]", businessIdList, result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[FINANCE服务调用异常:effectiveScanRemoteApi-queryBusinessBinding]", e);
            throw new BusinessException(e.getMessage());
        }
    }

}
