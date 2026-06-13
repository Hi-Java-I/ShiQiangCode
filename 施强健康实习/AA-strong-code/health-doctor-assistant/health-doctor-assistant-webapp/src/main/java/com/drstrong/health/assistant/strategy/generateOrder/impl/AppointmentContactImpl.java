package com.drstrong.health.assistant.strategy.generateOrder.impl;

import com.drstrong.health.assistant.model.request.GenerateOrderRequest;
import com.drstrong.health.assistant.strategy.generateOrder.IGenerateOrderStrategy;
import com.drstrong.health.common.model.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/4/18
 */
@Slf4j
@Component("AppointmentContactGenerateOrder")
public class AppointmentContactImpl extends GenerateOrderParent implements IGenerateOrderStrategy {
    @Override
    public Result<Void> generateOrder(GenerateOrderRequest request) {
        return super.commonGenerateOrder(request);
    }
}
