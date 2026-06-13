package com.drstrong.health.order.remote.outer.plus;

import cn.strong.common.exception.ParamValiateException;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.order.config.MqTopicConfig;
import com.drstrong.health.order.config.OrderConfig;
import com.drstrong.health.order.constants.constant.OrderConstant;
import com.drstrong.health.order.constants.enums.OrderSourceEnum;
import com.drstrong.health.order.constants.enums.QyWeixinUserEnum;
import com.drstrong.health.order.model.vo.OrderSubmitResultVO;
import com.drstrong.health.order.utils.QiWeiMessageUtil;
import com.drstrong.health.payment.model.request.inner.UnifiedOrderRequestBO;
import com.drstrong.health.payment.model.response.his.PaymentHisPayDetailResponse;
import com.drstrong.health.payment.model.response.inner.CommonResponse;
import com.drstrong.health.payment.model.response.inner.PayQueryResultBO;
import com.drstrong.health.payment.model.response.inner.UnifiedOrderResultBO;
import com.drstrong.health.payment.remote.api.PayFacade;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * @ClassName: PayRemotePlusService
 * @Author:fant
 * @Description: 支付中心远程接口二次封装
 * @Date:Create in 11:33 2021/12/20
 * @version: v1.0
 */
@Service
@Slf4j
public class PayRemotePlusService {
    @Resource
    private PayFacade payFacade;

    @Resource
    private UserRemotePlusService userRemotePlusService;

    @Resource
    private MqTopicConfig mqTopicConfig;

    @Resource
    OrderConfig orderConfig;

    /**
     * 调起支付远程接口，发送5分钟延时队列，如果时间到了，还没有回调支付（即状态仍是待支付），则需要主动查询支付状态，仍然失败，需要发送企微告警信息
     *
     * @param userId
     * @param orderId
     * @param orderSn
     * @param totalAmount
     * @return
     */
    public OrderSubmitResultVO pay(Long userId, Long orderId, String orderSn, Integer originType, Integer totalAmount, String ip, String token, Integer agencyId, String psnToken) {
        if (null == userId || null == orderId || StringUtils.isBlank(orderSn) || null == totalAmount || StringUtils.isBlank(token)) {
            log.warn("pay userId:{},orderId:{},orderSn:{},totalAmount:{},token:{}", userId, orderId, orderSn, totalAmount, token);
            throw new ParamValiateException("调用支付失败!");
        }
        String openId = userRemotePlusService.getPatientAppletOpenId(token);
        UnifiedOrderRequestBO unifiedOrderRequestBO = new UnifiedOrderRequestBO(userId, "", Objects.isNull(originType) ? OrderSourceEnum.APPLET.getCode() : originType, 1, orderSn, orderId, orderSn, openId, totalAmount, ip, mqTopicConfig.getPayCallBackTopic(), 1, agencyId, null, psnToken);
        UnifiedOrderResultBO unifiedOrderResultBO = null;
        log.info("invoke productRemoteFacade.pay param:{}", unifiedOrderRequestBO);
        //4.传订单id调起支付
        CommonResponse<UnifiedOrderResultBO> payResult = null;
        try {
            payResult = payFacade.pay(unifiedOrderRequestBO);
        } catch (ParamValiateException e) {
            log.error("invoke productRemoteFacade.pay an error occurred,param:{}", unifiedOrderRequestBO, e);
            throw new ParamValiateException("调用支付失败!");
        }
        log.info("invoke productRemoteFacade.pay result:{}", JSON.toJSONString(payResult));
        if (null == payResult) {
            log.error("调用支付远程接口失败，请求参数:unifiedOrderRequestBO:{}", unifiedOrderRequestBO);
            throw new ParamValiateException("调用支付远程接口接口为空!");
        }
        if (!Objects.equals(OrderConstant.PAY_SUCCEED, payResult.getCode())) {
            log.error("调用支付远程接口返回状态失败，请求参数:unifiedOrderRequestBO:{}", unifiedOrderRequestBO);
            throw new ParamValiateException("调用支付远程接口返回状态失败!msg:" + payResult.getMsg());
        }
        unifiedOrderResultBO = payResult.getData();

        OrderSubmitResultVO orderSubmitResultVO = new OrderSubmitResultVO();
        BeanUtils.copyProperties(unifiedOrderResultBO, orderSubmitResultVO);
        return orderSubmitResultVO;
    }


    /**
     * 关单远程接口封装
     *
     * @param combineOrderSn
     * @return
     */
    public Boolean closeOrder(String combineOrderSn) {
        if (StringUtils.isBlank(combineOrderSn)) {
            throw new ParamValiateException("closeOrder 订单编号不能为空!");
        }
        CommonResponse<Integer> closeOrderResult = null;
        try {
            closeOrderResult = payFacade.closeOrder(combineOrderSn);
        } catch (Exception e) {
            log.error("invoke productRemoteFacade.closeOrder an error occurred,param:{}", combineOrderSn, e);
            throw new ParamValiateException("调用关单接口失败");
        }
        if (null == closeOrderResult) {
            log.error("调用支付关单远程接口失败，请求参数:combineOrderSn:{}", combineOrderSn);
            throw new ParamValiateException("调用支付关单远程接口接口为空");
        }
        if (!Objects.equals(OrderConstant.PAY_SUCCEED, closeOrderResult.getCode())) {
            throw new ParamValiateException("调用支付关单远返回状态失败");
        }
        log.info("调用关单接口成功，虚拟父订单号为：{}", combineOrderSn);
        return OrderConstant.CLOSE_SUCCEED.equals(closeOrderResult.getData());
    }


    /**
     * 主动查询支付结果远程接口封装
     *
     * @param orderSn
     * @return
     */
    public PayQueryResultBO payQuery(String orderSn) {
        if (StringUtils.isBlank(orderSn)) {
            throw new ParamValiateException("payQuery 订单编号不能为空!");
        }
        CommonResponse<PayQueryResultBO> queryResultBOResult = null;
        try {
            queryResultBOResult = payFacade.payQuery(orderSn);
        } catch (Exception e) {
            log.error("invoke productRemoteFacade.payQuery an error occurred,param:{}", orderSn, e);
            throw new ParamValiateException("主动查询支付结果远程接口失败");
        }
        if (null == queryResultBOResult) {
            log.error("调用支付关单远程接口失败，请求参数:orderSn:{}", orderSn);
            QiWeiMessageUtil.send(Lists.newArrayList(QyWeixinUserEnum.ALL.getCode()), "订单支付回调超时，主动调用支付中心失败订单编号:" + orderSn, orderConfig.getOrderRobot());
            throw new ParamValiateException("主动查询支付结果远程接口失败");
        }
        if (!queryResultBOResult.isSuccess()) {
            log.error("调用支付查询远程返回状态失败，请求参数:orderSn:{}", orderSn);
            QiWeiMessageUtil.send(Lists.newArrayList(QyWeixinUserEnum.ALL.getCode()), "调用支付查询远程返回状态失败，请求订单编号:" + orderSn, orderConfig.getOrderRobot());
        }
        return queryResultBOResult.getData();
    }

    /**
     * 获取医保支付明细
     *
     */
    public List<PaymentHisPayDetailResponse> getPaymentHisPayDetail(String combineOrderSn) {
        if (StringUtils.isBlank(combineOrderSn)) {
            throw new ParamValiateException("获取医保支付明细 虚拟父订单编号不能为空!");
        }
        Result<List<PaymentHisPayDetailResponse>> paymentHisPayDetailResponseResult = null;
        try {
            paymentHisPayDetailResponseResult = payFacade.getPaymentHisPayDetail(combineOrderSn);
        } catch (Exception e) {
            log.error("invoke payFacade.getPaymentHisPayDetail an error occurred,param:{}", combineOrderSn, e);
            throw new ParamValiateException("调用支付获取医保支付明细远程接口失败");
        }
        if (null == paymentHisPayDetailResponseResult) {
            log.error("调用支付获取医保支付明细远程接口失败，请求参数:combineOrderSn:{}", combineOrderSn);
            throw new ParamValiateException("调用支付获取医保支付明细远程接口失败");
        }
        if (!paymentHisPayDetailResponseResult.isSuccess()) {
            log.error("调用支付获取医保支付明细远程接口失败，请求参数:combineOrderSn:{}", combineOrderSn);
        }
        return paymentHisPayDetailResponseResult.getData();
    }


}
