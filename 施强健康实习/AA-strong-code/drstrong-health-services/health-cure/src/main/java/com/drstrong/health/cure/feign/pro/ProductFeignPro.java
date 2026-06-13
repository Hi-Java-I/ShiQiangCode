package com.drstrong.health.cure.feign.pro;

import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.product.model.response.product.ConsultFeeResponse;
import com.drstrong.health.product.remote.api.product.SkuBusinessRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;

@Service
@Slf4j
public class ProductFeignPro {

    @Resource
    private SkuBusinessRemoteApi skuBusinessRemoteApi;

    public ConsultFeeResponse queryConsultationFeeByAgencyId(Integer agencyId) {
        try {
            log.info("queryConsultationFeeByAgencyId request:{}", JSONObject.toJSONString(agencyId));
            Result<ConsultFeeResponse> result = skuBusinessRemoteApi.queryConsultationFeeByAgencyId(agencyId);
            if (result != null && Objects.equals(result.getCode(), "0") && result.getData() != null) {
                return result.getData();
            } else {
                return null;
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("[product服务调用异常:selectById]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

}
