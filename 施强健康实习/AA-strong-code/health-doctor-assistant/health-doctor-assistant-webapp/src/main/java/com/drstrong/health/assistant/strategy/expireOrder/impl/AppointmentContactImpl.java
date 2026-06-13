package com.drstrong.health.assistant.strategy.expireOrder.impl;

import com.drstrong.health.assistant.model.request.ExpireOrderRequest;
import com.drstrong.health.assistant.model.request.GenerateOrderRequest;
import com.drstrong.health.assistant.strategy.expireOrder.IExpireOrderStrategy;
import com.drstrong.health.assistant.strategy.generateOrder.IGenerateOrderStrategy;
import com.drstrong.health.assistant.strategy.generateOrder.impl.GenerateOrderParent;
import com.drstrong.health.common.model.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/4/18
 */
@Slf4j
@Component("AppointmentContactExpireOrder")
public class AppointmentContactImpl extends ExpireOrderParent implements IExpireOrderStrategy {
    @Override
    public Result<Void> expireOrder(ExpireOrderRequest request) {
        return super.expireOneOrder(request);
    }
}
