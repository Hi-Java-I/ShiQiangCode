package com.drstrong.health.datasync.service.mall.payment;

import com.drstrong.health.datasync.model.mall.payment.PaymentOrderPayInfoDO;

/**
 * @author huangpeng
 * @description PaymentOrderPayInfoService
 * @since 2024/1/22
 */

public interface PaymentOrderPayInfoService {

    PaymentOrderPayInfoDO getInfoByOrderSn(String orderSn);
}
