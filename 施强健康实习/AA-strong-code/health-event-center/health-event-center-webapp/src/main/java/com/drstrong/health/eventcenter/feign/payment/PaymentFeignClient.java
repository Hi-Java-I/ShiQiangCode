package com.drstrong.health.eventcenter.feign.payment;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.payment.mq.model.PayCallbackMqMsg;
import com.drstrong.health.payment.mq.model.PayQueryMqMsg;
import com.drstrong.health.payment.mq.model.PaySyncMqMsg;
import com.drstrong.health.payment.mq.model.RefundCallbackMqMsg;
import com.drstrong.health.payment.mq.model.RefundQueryMqMsg;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * @author gujiadi@cnstrong.cn
 * @date 2022/8/4
 */
@FeignClient(name = ServiceNameConstants.HEALTH_NEW_PAYMENT, url = "${feign.url.payment}")
public interface PaymentFeignClient {

    @PostMapping(value = "/inner/mq/payment/payNotify")
    void payNotify(PayCallbackMqMsg payCallbackMqMsg);

    @PostMapping(value = "/inner/mq/payment/refundNotify")
    void refundNotify(RefundCallbackMqMsg refundCallbackMqMsg);

    @PostMapping(value = "/inner/mq/payment/payQuery")
    void payQuery(PayQueryMqMsg payQueryMqMsg);

    @PostMapping(value = "/inner/mq/payment/refundQuery")
    void refundQuery(RefundQueryMqMsg refundQueryMqMsg);

    @PostMapping(value = "/inner/mq/payment/syncPayInfo")
    void syncPayInfo(PaySyncMqMsg paySyncMqMsg);
}
