package com.drstrong.health.cure.util;

import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.cure.bo.old.NewUnifiedOrderRequestBO;
import com.drstrong.health.cure.bo.old.NewUnifiedOrderResultBO;
import com.drstrong.health.cure.bo.old.UnifiedOrderRequestBO;
import com.drstrong.health.cure.bo.old.UnifiedOrderResultBO;
import com.drstrong.health.cure.feign.NewPayFeign;
import com.drstrong.health.cure.feign.PayFeign;
import com.drstrong.health.cure.vo.old.ResponseVO;
import lombok.extern.slf4j.Slf4j;

/**
 * <p>
 * </p>
 *
 * @author xialiang
 * @since Created in 16:27 2021/12/23
 */
@Slf4j
public class PayUtil {
    public static UnifiedOrderResultBO oldPay(UnifiedOrderRequestBO unifiedOrderRequestBO, PayFeign payFeign) {
        ResponseVO<UnifiedOrderResultBO> pay = payFeign.pay(unifiedOrderRequestBO);
        if (pay != null && pay.getCode() == 0) {
            log.info("调用旧支付预支付接口成功，返回结果：{}", pay);
            return pay.getData().get(0);
        }else {
            log.error("调用旧支付预支付接口失败");
            throw new BusinessException("调用预支付接口失败");
        }
    }
    public static UnifiedOrderResultBO newPay(UnifiedOrderRequestBO request, NewPayFeign newPayFeign) {
        NewUnifiedOrderRequestBO build = NewUnifiedOrderRequestBO.builder()
                .ucUserId(request.getUserId())
                .origin(request.getOriginType())
                .orderType(2)
                .orderSn(request.getOrderSn())
                .body(request.getOrderSn())
                .openId(request.getOpenId())
                .totalFee(request.getTotalFee())
                .ip(request.getIp())
                .notifyBusinessWay(request.getNotifyBusinessUrl())
                .notifyType(2)
                .mchId(request.getAgencyId())
                .build();
        Result<NewUnifiedOrderResultBO> pay = newPayFeign.pay(build);
        log.info("调用新支付成功:{}", pay);
        NewUnifiedOrderResultBO data = pay.getData();
        return UnifiedOrderResultBO.builder()
                .appId(data.getAppId())
                .timeStamp(data.getTimeStamp())
                .nonceStr(data.getNonceStr())
                .packageStr(data.getPackageStr())
                .signType(data.getSignType())
                .paySign(data.getPaySign())
                .tradeSn(data.getTradeSn())
                .build();
    }
}
