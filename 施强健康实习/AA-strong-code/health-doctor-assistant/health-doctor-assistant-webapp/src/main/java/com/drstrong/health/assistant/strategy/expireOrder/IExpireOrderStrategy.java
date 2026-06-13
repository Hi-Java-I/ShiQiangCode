package com.drstrong.health.assistant.strategy.expireOrder;

import com.drstrong.health.assistant.model.request.ExpireOrderRequest;
import com.drstrong.health.common.model.Result;

/**
 * @author liping
 * @since 2022/1/21
 * 策略模式失效工单接口
 */
public interface IExpireOrderStrategy {

    /**
     * 失效工单
     * @param request
     * @return
     */
    Result<Void> expireOrder(ExpireOrderRequest request);

}
