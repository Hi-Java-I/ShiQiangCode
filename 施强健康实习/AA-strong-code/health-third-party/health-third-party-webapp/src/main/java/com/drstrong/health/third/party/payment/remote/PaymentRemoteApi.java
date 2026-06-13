package com.drstrong.health.third.party.payment.remote;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.third.party.config.RouteFeignHeaderConfig;
import com.drstrong.health.third.party.model.route.constant.RouteConstant;
import com.drstrong.health.third.party.model.route.request.RouteCallbackRequest;
import com.drstrong.health.third.party.route.parse.annotation.Route;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.servlet.http.HttpServletRequest;

@FeignClient(name = ServiceNameConstants.HEALTH_NEW_PAYMENT, url = "${feign.url.payment}", configuration = RouteFeignHeaderConfig.class)
public interface PaymentRemoteApi {

    @ApiOperation("微信支付回调")
    @PostMapping("/inner/third/payment/wx-callback/pay/{channelSn}")
    String wxPayCallback(@PathVariable String channelSn, HttpServletRequest request);

    @ApiOperation("微信退款回调")
    @PostMapping("/inner/third/payment/wx-callback/refund/{channelSn}")
    String wxRefundCallback(@PathVariable String channelSn, HttpServletRequest request);

    @Route(callbackType = RouteConstant.CALLBACK_TYPE_MIDDLE_PLATFORM_PAY)
    @ApiOperation("中台支付回调")
    @PostMapping("/inner/third/payment/mp-callback/pay")
    String mpPayCallback(@RequestBody RouteCallbackRequest request);

    @Route(callbackType = RouteConstant.CALLBACK_TYPE_MIDDLE_PLATFORM_REFUND)
    @ApiOperation("中台退款回调")
    @PostMapping("/inner/third/payment/mp-callback/refund")
    String mpRefundCallback(@RequestBody RouteCallbackRequest request);
    @Route(callbackType = RouteConstant.CALLBACK_TYPE_ALI_PAY)
    @ApiOperation("支付宝支付回调")
    @PostMapping("/inner/third/payment/zfb-callback/pay")
    String zfbPayCallback(@RequestBody RouteCallbackRequest request);
}
