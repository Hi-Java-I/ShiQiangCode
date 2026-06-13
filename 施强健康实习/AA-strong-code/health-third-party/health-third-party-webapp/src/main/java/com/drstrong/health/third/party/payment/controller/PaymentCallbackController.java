package com.drstrong.health.third.party.payment.controller;

import com.drstrong.health.payment.model.request.middlepaltform.MPPayNotifyRequestBo;
import com.drstrong.health.payment.model.request.middlepaltform.MPRefundNotifyRequestBO;
import com.drstrong.health.payment.model.request.third.MpPayCallbackRequest;
import com.drstrong.health.payment.model.request.third.MpRefundCallbackRequest;
import com.drstrong.health.third.party.payment.service.IPaymentService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;


/**
 * @author zkp
 * @Description
 * @date Created in 15:50 2022/10/25
 */
@RestController
@RequestMapping("payment")
@Slf4j
@Api(tags = {"支付回调接口"})
public class PaymentCallbackController {

    @Autowired
    IPaymentService paymentService;


    @ApiOperation("微信支付回调【暂不使用】")
    @PostMapping("/wx-callback/pay/{channelSn}")
    public String wxPayCallback(@PathVariable String channelSn, HttpServletRequest request){
        return paymentService.wxPayCallback(channelSn,request);
    }

    @ApiOperation("微信退款回调【暂不使用】")
    @PostMapping("/wx-callback/refund/{channelSn}")
    public String wxRefundCallback(@PathVariable String channelSn, HttpServletRequest request){
        return paymentService.wxRefundCallback(channelSn, request);
    }

    @ApiOperation("支付宝支付回调")
    @PostMapping("/zfb-callback/pay/{channelSn}")
    public String zfbPayCallback(@PathVariable String channelSn, HttpServletRequest request){
        return paymentService.zfbPayCallback(channelSn,request);
    }

    @ApiOperation("中台支付回调")
    @PostMapping("/mp-callback/pay/{channelSn}")
    public String mpPayCallback(@PathVariable String channelSn, MPPayNotifyRequestBo mpPayNotifyRequestBo){
        MpPayCallbackRequest request = new MpPayCallbackRequest();
        request.setChannelSn(channelSn);
        request.setMpPayNotifyRequestBo(mpPayNotifyRequestBo);
        return paymentService.mpPayCallback(request);
    }


    @ApiOperation("中台退款回调")
    @PostMapping("/mp-callback/refund/{channelSn}")
    public String mpRefundCallback(@PathVariable String channelSn, MPRefundNotifyRequestBO mpRefundNotifyRequestBO){
        MpRefundCallbackRequest request = new MpRefundCallbackRequest();
        request.setChannelSn(channelSn);
        request.setMpRefundNotifyRequestBO(mpRefundNotifyRequestBO);
        return paymentService.mpRefundCallback(request);
    }

}
