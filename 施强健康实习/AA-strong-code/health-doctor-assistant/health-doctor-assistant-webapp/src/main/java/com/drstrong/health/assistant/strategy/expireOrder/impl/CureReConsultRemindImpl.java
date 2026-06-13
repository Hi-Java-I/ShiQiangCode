package com.drstrong.health.assistant.strategy.expireOrder.impl;

import com.drstrong.health.assistant.model.request.ExpireOrderRequest;
import com.drstrong.health.assistant.model.request.GenerateOrderRequest;
import com.drstrong.health.assistant.strategy.expireOrder.IExpireOrderStrategy;
import com.drstrong.health.assistant.strategy.generateOrder.IGenerateOrderStrategy;
import com.drstrong.health.assistant.strategy.generateOrder.impl.GenerateOrderParent;
import com.drstrong.health.common.model.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;


@Slf4j
@Component("FollowupReminderExpireOrder")
public class CureReConsultRemindImpl extends ExpireOrderParent implements IExpireOrderStrategy {
    @Override
    public Result<Void> expireOrder(ExpireOrderRequest request) {
        return super.expireOneOrder(request);
    }
}
