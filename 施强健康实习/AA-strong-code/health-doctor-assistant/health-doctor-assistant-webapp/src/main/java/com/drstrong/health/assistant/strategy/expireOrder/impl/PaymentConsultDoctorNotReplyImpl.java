package com.drstrong.health.assistant.strategy.expireOrder.impl;

import com.drstrong.health.assistant.model.request.ExpireOrderRequest;
import com.drstrong.health.assistant.strategy.expireOrder.IExpireOrderStrategy;
import com.drstrong.health.common.model.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @author liping
 * @since 2022/2/11
 */
@Slf4j
@Component("PaymentConsultDoctorNotReplyExpireOrder")
public class PaymentConsultDoctorNotReplyImpl extends ExpireOrderParent implements IExpireOrderStrategy {
    @Override
    public Result<Void> expireOrder(ExpireOrderRequest request) {
        return super.expireOneOrder(request);
    }
}
