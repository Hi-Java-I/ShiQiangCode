package com.drstrong.health.assistant.strategy.generateOrder;

import com.drstrong.health.assistant.model.request.GenerateOrderRequest;
import com.drstrong.health.common.model.Result;

/**
 * @author liping
 * @since 2022/1/21
 * 策略模式生成工单接口
 */
public interface IGenerateOrderStrategy {

    /**
     * 生成工单
     * @param request
     * @return
     */
    Result<Void> generateOrder(GenerateOrderRequest request);

}
