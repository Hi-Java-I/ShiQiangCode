package com.drstrong.health.order.remote.outer.plus;

import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.product.model.response.product.ConsultFeeResponse;
import com.drstrong.health.product.remote.api.product.SkuBusinessRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/12/26 20:41
 */
@Slf4j
@Service
public class SkuBusinessRemoteApiPlus {

    @Resource
    private SkuBusinessRemoteApi skuBusinessRemoteApi;

    public ConsultFeeResponse queryConsultationFeeByAgencyId(Integer agencyId) {
        Ensure.that(agencyId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);

        try {
            Result<ConsultFeeResponse> result = skuBusinessRemoteApi.queryConsultationFeeByAgencyId(agencyId);
            if (null != result && result.isSuccess()) {
                return result.getData();
            } else {
                log.error("调用商品服务失败 result:{}", result);
                return null;
            }
        } catch (Exception e) {
            log.error("调用商品服务查询诊疗费sku失败", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }
}
