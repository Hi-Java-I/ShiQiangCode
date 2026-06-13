package com.drstrong.health.user.remote;

import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.tax.linlong.request.*;
import com.drstrong.health.third.party.model.tax.linlong.response.BizStatusModel;
import com.drstrong.health.third.party.model.tax.linlong.response.UserContractModel;
import com.drstrong.health.third.party.model.tax.linlong.response.UserStatusResponse;
import com.drstrong.health.third.party.remote.api.tax.linlong.LinLongTaxRemoteApi;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author gujiadi@cnstrong.cn
 * @date 2022/9/20
 */
@Slf4j
@Component
public class LinLongTaxFacadePlus {

    @Resource
    private LinLongTaxRemoteApi linLongTaxRemoteApi;

    public void userAudit(UserAuditRequest userAuditRequest) {
        try {
            Result<Void> result = linLongTaxRemoteApi.userAudit(userAuditRequest);
            if (!result.isSuccess()) {
                log.error("[三方服务调用异常:userAudit] userName:{}, mobile:{}, result:{}", userAuditRequest.getUserName(), userAuditRequest.getMobile(), result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[三方服务调用异常:userAudit]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public BizStatusModel userBizAudit(UserBizStatusRequest userBizStatusRequest) {
        try {
            Result<BizStatusModel> result = linLongTaxRemoteApi.userBizAudit(userBizStatusRequest);
            if (result.isSuccess()) {
                return result.getData();
            } else {
                log.error("[三方服务调用异常:userBizAudit]  result:{}", result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[三方服务调用异常:userBizAudit]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public void userFile(UserFileRequest userFileRequest) {
        try {
            Result<Void> result = linLongTaxRemoteApi.userFile(userFileRequest);
            if (!result.isSuccess()) {
                log.error("[三方服务调用异常:userFile]  result:{}", result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[三方服务调用异常:userFile]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public boolean contractApply(ContractApplyRequest contractApplyRequest) {
        try {
            Result<Void> result = linLongTaxRemoteApi.contractApply(contractApplyRequest);
            if (!result.isSuccess()) {
                log.error("[三方服务调用异常:contractApply]  result:{}", result.getMsg());
                return false;
            }
        } catch (Exception e) {
            log.error("[三方服务调用异常:contractApply]", e);
            throw new BusinessException(e.getMessage());
        }
        return true;
    }

    public boolean contractUpload(ContractUploadRequest contractUploadRequest) {
        try {
            Result<Void> result = linLongTaxRemoteApi.contractUpload(contractUploadRequest);
            if (!result.isSuccess()) {
                log.error("[三方服务调用异常:contractApply]  result:{}", result.getMsg());
                return false;
            }
        } catch (Exception e) {
            log.error("[三方服务调用异常:contractApply]", e);
            throw new BusinessException(e.getMessage());
        }
        return true;
    }


    public List<UserContractModel> userContractListQuery(UserContractListQueryRequest userContractListQueryRequest) {
        try {
            Result<List<UserContractModel>> result = linLongTaxRemoteApi.userContractListQuery(userContractListQueryRequest);
            if (result.isSuccess()) {
                return null != result.getData() ? result.getData() : Lists.newArrayList();
            } else {
                log.error("[三方服务调用异常:userContractListQuery]  result:{}", result.getMsg());
                return Lists.newArrayList();
            }
        } catch (Exception e) {
            log.error("[三方服务调用异常:userContractListQuery]", e);
            throw new BusinessException(e.getMessage());
        }
    }

    public UserStatusResponse queryUserStatus(QueryUserStatusRequest queryUserStatusRequest) {
        try {
            Result<UserStatusResponse> result = linLongTaxRemoteApi.queryUserStatus(queryUserStatusRequest);
            if (result.isSuccess()) {
                return result.getData();
            } else {
                log.error("[三方服务调用异常:queryUserStatus]  result:{}", result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[三方服务调用异常:queryUserStatus]", e);
            throw new BusinessException(e.getMessage());
        }
    }
}
