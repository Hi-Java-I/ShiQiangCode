package com.drstrong.health.user.remote;

import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.finance.model.request.SendLogRequest;
import com.drstrong.health.finance.model.request.TaxStatusRequest;
import com.drstrong.health.finance.model.request.UpdateTaxStatusRequest;
import com.drstrong.health.finance.model.response.AuditStatusResponse;
import com.drstrong.health.finance.model.response.TaxStatusResponse;
import com.drstrong.health.finance.remote.api.SettlementApi;
import com.drstrong.health.finance.remote.api.TaxStatusRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/9/20
 */
@Slf4j
@Component
public class TaxStatusRemotePlus {

    @Autowired
    private TaxStatusRemoteApi taxStatusRemoteApi;

    @Autowired
    private SettlementApi settlementApi;

    public List<AuditStatusResponse> getAuditStatusByUcUserId(Long ucUserId) {
        try {
            Result<List<AuditStatusResponse>> result = taxStatusRemoteApi.getAuditStatusByUcUserId(ucUserId);
            if (result.isSuccess()) {
                return result.getData() != null ? result.getData() : new ArrayList<>();
            } else {
                log.error("[财务服务调用异常:getAuditStatusByUcUserId] ucUserId:{}, result:{}", ucUserId, result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[财务服务调用异常:getAuditStatusByUcUserId]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public void updateAuditStatus(Long ucUserId, Integer agencyId, Integer auditStatus, String remark) {
        try {
            Result<Void> result = taxStatusRemoteApi.updateAuditStatus(ucUserId, agencyId, auditStatus, remark);
            if (!result.isSuccess()) {
                log.error("[财务服务调用异常:updateAuditStatus] ucUserId:{}, agencyId:{}, auditStatus:{}, result:{}", ucUserId, agencyId, auditStatus, result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[财务服务调用异常:updateAuditStatus]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public void updateTaxStatus(UpdateTaxStatusRequest updateTaxStatusRequest) {
        try {
            Result<Void> result = settlementApi.updateTaxStatus(updateTaxStatusRequest);
            if (!result.isSuccess()) {
                log.error("[财务服务调用异常:updateTaxStatus] params:{}, result:{}", updateTaxStatusRequest, result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[财务服务调用异常:updateTaxStatus]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public TaxStatusResponse selectByUcUserIdAndAgencyId(Long ucUserId, Integer agencyId) {
        try {
            Result<TaxStatusResponse> result = taxStatusRemoteApi.selectByUcUserIdAndAgencyId(ucUserId, agencyId);
            if (result.isSuccess()) {
                return result.getData();
            } else {
                log.error("[财务服务调用异常:selectByUcUserIdAndAgencyId] ucUserId:{}, agencyId:{} ,result:{}", ucUserId, agencyId, result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[财务服务调用异常:selectByUcUserIdAndAgencyId]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public void sendLog(SendLogRequest sendLogRequest) {
        try {
            Result<Void> result = taxStatusRemoteApi.sendLog(sendLogRequest);
            if (!result.isSuccess()) {
                log.error("[财务服务调用异常:sendLog] ucUserId:{}, userName:{}, taxId:{}, result:{}", sendLogRequest.getUcUserId(), sendLogRequest.getUserName(), sendLogRequest.getTaxId(), result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[财务服务调用异常:sendLog]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public TaxStatusResponse selectById(Long taxId) {
        try {
            Result<TaxStatusResponse> result = taxStatusRemoteApi.selectById(taxId);
            if (result.isSuccess()) {
                return result.getData();
            } else {
                log.error("[财务服务调用异常:selectById] taxId:{}, result:{}", taxId, result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[财务服务调用异常:selectById]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public List<TaxStatusResponse> selectByTaxStatus(List<Integer> taxStatus) {
        try {
            Result<List<TaxStatusResponse>> result = taxStatusRemoteApi.selectByTaxStatus(taxStatus);
            if (result.isSuccess()) {
                return result.getData();
            } else {
                log.error("[财务服务调用异常:selectByTaxStatus] taxStatus:{}, result:{}", taxStatus, result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[财务服务调用异常:selectByTaxStatus]", e);
            throw new BusinessException(e.getMessage());
        }
    }


    /**
     * 根据ucUserId和agencyId批量查询
     *
     * @param addedDoctorIds
     * @param agencyId
     * @return
     */
    public List<TaxStatusResponse> selectByUcUserIdsAndAgencyId(List<Long> addedDoctorIds, Integer agencyId) {
        try {
            TaxStatusRequest taxStatusRequest =  new TaxStatusRequest();
            taxStatusRequest.setAgencyId(agencyId);
            taxStatusRequest.setUcUserIds(addedDoctorIds);
            log.info("[selectByUcUserIdsAndAgencyId] taxStatusRequest:{}", JSONObject.toJSONString(taxStatusRequest));
            Result<List<TaxStatusResponse>> result = taxStatusRemoteApi.selectByUcUserIdsAndAgencyId(taxStatusRequest);
            log.info("[selectByUcUserIdsAndAgencyId]  result:{}", JSONObject.toJSONString(result));
            if (result.isSuccess()) {
                return Optional.ofNullable(result).map(Result::getData).orElse(new ArrayList<>());
            } else {
                log.error("[财务服务调用异常:selectByUcUserIdsAndAgencyId] addedDoctorIds:{}, agencyId:{}, result:{}", addedDoctorIds, agencyId, result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[财务服务调用异常:selectByUcUserIdsAndAgencyId]", e);
            throw new BusinessException(e.getMessage());
        }
    }
}
