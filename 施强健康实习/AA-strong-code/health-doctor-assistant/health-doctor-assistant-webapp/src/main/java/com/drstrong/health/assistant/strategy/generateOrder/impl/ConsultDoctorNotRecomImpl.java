package com.drstrong.health.assistant.strategy.generateOrder.impl;

import com.drstrong.health.assistant.feign.IRecomRemoteFeignClient;
import com.drstrong.health.assistant.model.request.GenerateOrderRequest;
import com.drstrong.health.assistant.strategy.generateOrder.IGenerateOrderStrategy;
import com.drstrong.health.common.model.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author liping
 * @since 2022/2/11
 */
@Slf4j
@Component("ConsultDoctorNotRecomGenerateOrder")
public class ConsultDoctorNotRecomImpl extends GenerateOrderParent implements IGenerateOrderStrategy {

    @Autowired
    private IRecomRemoteFeignClient recomRemoteFeignClient;
    @Override
    public Result<Void> generateOrder(GenerateOrderRequest request) {
        Boolean recomOfflineFlag = recomRemoteFeignClient.getRecomOfflineFlag(request.getDoctorId(),request.getPatientId(),request.getAlternateField());
        if(recomOfflineFlag){
            log.warn("医生已开具线下处方: 请求参数 {}", request);
            return Result.failed("医生已开具线下处方");
        }
        return super.commonGenerateOrder(request);
    }
}
