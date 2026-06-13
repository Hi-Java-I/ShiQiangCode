package com.drstrong.health.cure.feign.pro;

import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.payment.model.response.inner.PayRecordInfoResponse;
import com.drstrong.health.payment.remote.api.InnerPaymentFacade;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/1/12 10:10
 */
@Service
@Slf4j
public class PaymentPlus {
    @Resource
    private InnerPaymentFacade innerPaymentFacade;

    public PayRecordInfoResponse queryByTransactionId(String transactionId) {
        if (CharSequenceUtil.isEmpty(transactionId)) {
            return null;
        }

        try {
            Result<PayRecordInfoResponse> result = innerPaymentFacade.queryByTransactionId(transactionId);
            log.info("invoke com.drstrong.health.cure.feign.pro.PaymentPlus.queryByTransactionId, param:{}, result:{}", transactionId, result);
            if (null != result && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("invoke com.drstrong.health.cure.feign.pro.PaymentPlus.queryByTransactionId, param:{}", transactionId, e);
        }
        return null;
    }


    public PayRecordInfoResponse queryByOrderSn(String orderSn) {
        if (CharSequenceUtil.isEmpty(orderSn)) {
            return null;
        }

        try {
            Result<PayRecordInfoResponse> result = innerPaymentFacade.queryByOrderSn(orderSn);
            log.info("invoke com.drstrong.health.cure.feign.pro.PaymentPlus.queryByOrderSn, param:{}, result:{}", orderSn, result);
            if (null != result && result.isSuccess()) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("invoke com.drstrong.health.cure.feign.pro.PaymentPlus.queryByOrderSn, param:{}", orderSn, e);
        }
        return null;
    }
}
