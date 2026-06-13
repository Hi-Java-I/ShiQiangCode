package com.drstrong.health.datasync.service.mall.payment;

import com.drstrong.health.datasync.model.mall.payment.PaymentRefundInfoDO;

/**
 * @author huangpeng
 * @description PaymentRefundInfoService
 * @since 2024/1/18
 */

public interface PaymentRefundInfoService {

    PaymentRefundInfoDO getByOrderSn(String orderSn);
}
