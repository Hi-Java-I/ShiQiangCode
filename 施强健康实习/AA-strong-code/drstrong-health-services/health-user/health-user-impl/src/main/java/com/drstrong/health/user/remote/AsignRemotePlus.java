package com.drstrong.health.user.remote;

import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.esign.asign.request.AddSignerRequest;
import com.drstrong.health.third.party.model.esign.asign.request.CreateContractRequest;
import com.drstrong.health.third.party.remote.api.esign.asign.AsignRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/9/21
 */
@Slf4j
@Component
public class AsignRemotePlus {

    @Resource
    private AsignRemoteApi asignRemoteApi;

    public void createContract(CreateContractRequest createContractRequest) {
        try {
            Result<Void> result = asignRemoteApi.createContract(createContractRequest);
            if (!result.isSuccess()) {
                log.error("[三方服务调用异常:createContract] createContractRequest:{},  result:{}", createContractRequest, result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[三方服务调用异常:createContract]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public String addSigner(AddSignerRequest addSignerRequest) {
        try {
            Result<String> result = asignRemoteApi.addSigner(addSignerRequest);
            if (result.isSuccess()) {
                return result.getData();
            } else {
                log.error("[三方服务调用异常:addSigner] addSignerRequest：{}， result:{}", addSignerRequest, result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[三方服务调用异常:addSigner]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public String getContractPwdSignUrl(String contractNo) {
        try {
            Result<String> result = asignRemoteApi.getContractPwdSignUrl(contractNo);
            if (result.isSuccess()) {
                return result.getData();
            } else {
                log.error("[三方服务调用异常:getContractPwdSignUrl] contractNo：{}， result:{}", contractNo, result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[三方服务调用异常:getContractPwdSignUrl]", e);
            throw new BusinessException(e.getMessage());
        }
    }
}
