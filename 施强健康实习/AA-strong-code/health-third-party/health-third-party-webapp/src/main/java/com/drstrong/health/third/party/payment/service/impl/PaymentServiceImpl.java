package com.drstrong.health.third.party.payment.service.impl;

import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.utils.JsonUtils;
import com.drstrong.health.payment.model.request.third.MpPayCallbackRequest;
import com.drstrong.health.payment.model.request.third.MpRefundCallbackRequest;
import com.drstrong.health.payment.model.request.wx.WXPayNotifyRequestBO;
import com.drstrong.health.payment.model.request.wx.WXRefundNotifyRequestBO;
import com.drstrong.health.payment.model.request.zfb.AliPayCallbackRequest;
import com.drstrong.health.payment.model.request.zfb.AliPayNotifyRequestBO;
import com.drstrong.health.third.party.payment.plus.PaymentRemotePlusService;
import com.drstrong.health.third.party.payment.service.IPaymentService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.beanutils.BeanUtils;
import org.checkerframework.checker.units.qual.A;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.io.BufferedReader;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author zkp
 */
@Slf4j
@Service
public class PaymentServiceImpl implements IPaymentService {


    @Autowired
    PaymentRemotePlusService paymentRemotePlusService;

    @Override
    public String wxPayCallback(String channelSn, HttpServletRequest request) {

        String body = "";
        try (BufferedReader reader = request.getReader()) {
            body = reader.lines().collect(Collectors.joining());
        } catch (Exception e) {
            e.printStackTrace();
            log.error("微信回调数据反序列化失败");
        }
        WXPayNotifyRequestBO wxPayNotifyRequestBO = JSONUtil.toBean(body, WXPayNotifyRequestBO.class);
        log.info("收到微信支付回调 wxPayNotifyRequestBO：{}", wxPayNotifyRequestBO);
        return paymentRemotePlusService.wxPayCallback(channelSn, request);
    }

    @Override
    public String wxRefundCallback(String channelSn, HttpServletRequest request) {

        String body = "";
        try (BufferedReader reader = request.getReader()) {
            body = reader.lines().collect(Collectors.joining());
        } catch (Exception e) {
            e.printStackTrace();
            log.error("微信退款回调数据反序列化失败");
        }
        WXRefundNotifyRequestBO wxRefundNotifyRequestBO = JSONUtil.toBean(body, WXRefundNotifyRequestBO.class);
        log.info("收到微信退款回调 wxRefundNotifyRequestBO：{}", wxRefundNotifyRequestBO);
        return paymentRemotePlusService.wxRefundCallback(channelSn, request);
    }

    @Override
    public String mpPayCallback(MpPayCallbackRequest request) {
        log.info("收到中台支付回调 MpPayCallbackRequest:{}", request);
        return paymentRemotePlusService.mpPayCallback(request);
    }

    @Override
    public String mpRefundCallback(MpRefundCallbackRequest request) {
        log.info("收到中台退款回调 MpRefundCallbackRequest:{}", request);
        return paymentRemotePlusService.mpRefundCallback(request);
    }

    @Override
    public String zfbPayCallback(String channelSn, HttpServletRequest request){
        Map<String, String> params = new HashMap<String, String>();
        Map requestParams = request.getParameterMap();
        for (Iterator iter = requestParams.keySet().iterator(); iter.hasNext(); ) {
            String name = (String) iter.next();
            String[] values = (String[]) requestParams.get(name);
            String valueStr = "";
            for (int i = 0; i < values.length; i++) {
                valueStr = (i == values.length - 1) ? valueStr + values[i] : valueStr + values[i] + ",";
            }
            //乱码解决，这段代码在出现乱码时使用。
            //valueStr = new String(valueStr.getBytes("ISO-8859-1"), "utf-8");
            params.put(name, valueStr);
        }
        log.info("收到支付宝支付回调参数：{}", JsonUtils.toJSONString(params));
        AliPayNotifyRequestBO aliPayNotifyRequestBO = null;
        try {
            aliPayNotifyRequestBO = (AliPayNotifyRequestBO) mapToObject(params, AliPayNotifyRequestBO.class);
        } catch (Exception e) {
            log.error("支付宝回调参数解析失败");
            throw new BusinessException("支付宝回调参数解析失败");
        }
        log.info("收到支付宝支付回调参数解析结果： aliPayNotifyRequestBO:{}", aliPayNotifyRequestBO);
        AliPayCallbackRequest aliPayCallbackRequest = new AliPayCallbackRequest();
        aliPayCallbackRequest.setChannelSn(channelSn);
        aliPayCallbackRequest.setParams(params);
        aliPayCallbackRequest.setAliPayNotifyRequestBO(aliPayNotifyRequestBO);
        return paymentRemotePlusService.zfbPayCallback(aliPayCallbackRequest);
    }

    public static Object mapToObject(Map<String, String> map, Class<?> beanClass) throws Exception {
        if (map == null)
            return null;
        Object obj = beanClass.newInstance();
        BeanUtils.populate(obj, map);
        return obj;
    }


}
