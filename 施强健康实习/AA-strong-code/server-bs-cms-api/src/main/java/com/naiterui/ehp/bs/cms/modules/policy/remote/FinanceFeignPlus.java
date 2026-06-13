package com.naiterui.ehp.bs.cms.modules.policy.remote;

import com.drstrong.health.assistant.enums.SubTaskBusinessTypeEnum;
import com.drstrong.health.assistant.model.response.subTask.WorkOrderSubTaskQueryListResponse;
import com.drstrong.health.assistant.remote.api.subTask.SubTaskRemoteApi;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.finance.model.request.policy.CommonPolicyActionsRequest;
import com.drstrong.health.finance.model.response.policy.CommonPolicyActionsResponse;
import com.drstrong.health.finance.model.response.policy.SkuCodePolicyDetailResponse;
import com.drstrong.health.finance.remote.api.PolicyInfoApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestParam;

import javax.annotation.Resource;
import java.util.List;

@Component
@Slf4j
public class FinanceFeignPlus {

    @Resource
    private PolicyInfoApi policyInfoApi;

    public SkuCodePolicyDetailResponse skuCodePolicyDetail(@RequestParam("skuCode") String skuCode) {
        try {
            Result<SkuCodePolicyDetailResponse> result = policyInfoApi.skuCodePolicyDetail(skuCode);
            if (!result.isSuccess()) {
                log.error("根据skuCode查询政策失败，skuCode:{}, result:{}", skuCode, result);
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
            log.info("根据skuCode查询政策成功，skuCode:{}, result:{}", skuCode, result);
            return result.getData();
        } catch (Exception e) {
            log.error("根据skuCode查询政策失败，skuCode:{}, error:{}", skuCode, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    public CommonPolicyActionsResponse commonPolicyManagerActions(List<CommonPolicyActionsRequest> request) {
        try {
            Result<CommonPolicyActionsResponse> result = policyInfoApi.commonPolicyManagerActions(request);
            if (!result.isSuccess()) {
                log.error("政策统一添加修改变更接口失败，result:{}", result);
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
            log.info("政策统一添加修改变更接口成功，result:{}", result);
            return result.getData();
        } catch (Exception e) {
            log.error("政策统一添加修改变更接口失败, request:{}, error:{}", request, e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }
}
