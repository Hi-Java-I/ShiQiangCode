package com.drstrong.health.cure.service.handler;

import cn.hutool.core.collection.CollectionUtil;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.cure.bo.old.NewRefundRequestBO;
import com.drstrong.health.cure.bo.old.RefundRequestBO;
import com.drstrong.health.cure.constants.BusinessConstant;
import com.drstrong.health.cure.entity.CureConsultOrder;
import com.drstrong.health.cure.entity.CureConsultOrderRelation;
import com.drstrong.health.cure.feign.NewPayFeign;
import com.drstrong.health.cure.feign.PayFeign;
import com.drstrong.health.cure.vo.old.ResponseVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author lx
 * @date 2022/1/5 9:41
 */
@Slf4j
@Service
public class RefundHandler {

    @Autowired
    PayFeign payFeign;

    @Value(("${ehp.domain.pay}"))
    private String gatewayDomain;


    @Value("${useNingBoPay}")
    Boolean useNewPay;

    @Autowired
    NewPayFeign newPayFeign;
    /**
     * 退费
     *
     * @param orderNo 订单号
     * @param refundFee 退费金额
     * @return
     * @author lx
     * @date 2022/1/5 9:43
     */
    public void refund(String orderNo, Integer refundFee) {
        log.info("退款金额refundFee：[{}]，订单号：{}", refundFee, orderNo);
        if (refundFee == null || refundFee == 0) {
            log.error("退费金额为空或0");
        }
        if (Boolean.TRUE.equals(useNewPay)) {
            NewRefundRequestBO build = NewRefundRequestBO.builder()
                    .refundFee(refundFee)
                    .orderSn(orderNo)
                    .totalFee(refundFee)
                    .notifyBusinessWay(gatewayDomain + BusinessConstant.REFUND_PAY_CALLBACK)
                    .notifyType(2)
                    .build();
            log.info("调用支付服务退费接口，参数：[{}]", build);
            Result<Void> refundResponseVO = newPayFeign.refund(build);
            log.info("调用支付服务退费接口，返回值：[{}]", refundResponseVO);
            if (refundResponseVO != null && !refundResponseVO.isSuccess()) {
                log.error("调用支付服务退费接口失败，CommonResponse:[{}]", refundResponseVO);
            }
        }else {
            RefundRequestBO refundRequestBO = RefundRequestBO.builder()
                    .orderSn(orderNo)
                    .refundFee(refundFee)
                    .totalFee(refundFee)
                    .notifyBusinessUrl(gatewayDomain + BusinessConstant.REFUND_PAY_CALLBACK)
                    .build();
            ResponseVO<Void> refund = payFeign.refund(refundRequestBO);
            log.info("调用支付服务退费接口，返回值：[{}]", refund);
            if (refund != null && refund.getCode() != 0) {
                log.error("调用支付服务退费接口失败，CommonResponse:[{}]", refund);
            }
        }
    }

    /**
     * 根据问诊订单退费
     * @param consultOrderList
     */
    public void refundByConsultOrder(List<CureConsultOrder> consultOrderList) {
        if (CollectionUtil.isEmpty(consultOrderList)) {
            return;
        }
        for (CureConsultOrder consultOrder : consultOrderList) {
            Integer payStatus = consultOrder.getPayStatus();
            Integer orderPayFee = consultOrder.getShouldPayAmount() - consultOrder.getDiscountAmount();
            if (payStatus == BusinessConstant.PayStatus.SUCCEED && orderPayFee > 0) {
                refund(consultOrder.getOrderNo(), orderPayFee);
            }
        }
    }

    public void refundByRealPayFee(CureConsultOrder consultOrder, Integer realPayFee) {
        if (consultOrder != null) {
            Integer orderPayFee = consultOrder.getShouldPayAmount() - consultOrder.getDiscountAmount();
            if (!orderPayFee.equals(realPayFee)) {
                log.error("订单支付金额和实际支付金额不同，订单支付金额orderPayFee:[{}],实际支付金额realPayFee:[{}]", orderPayFee, realPayFee);
            }
            if (orderPayFee > 0) {
                refund(consultOrder.getOrderNo(), realPayFee);
            } else {
                log.error("退费金额小于等于0，问诊订单信息:[{}]", consultOrder);
            }
        }
    }

    public void refundByRealPayFee(CureConsultOrderRelation consultOrder, Integer realPayFee) {
        if (consultOrder != null) {
            Integer orderPayFee = consultOrder.getShouldPayAmount() - consultOrder.getDiscountAmount();
            if (!orderPayFee.equals(realPayFee)) {
                log.error("订单支付金额和实际支付金额不同，订单支付金额orderPayFee:[{}],实际支付金额realPayFee:[{}]", orderPayFee, realPayFee);
            }
            if (orderPayFee > 0) {
                refund(consultOrder.getOrderNo(), realPayFee);
            } else {
                log.error("退费金额小于等于0，问诊订单信息:[{}]", consultOrder);
            }
        }
    }
}
