package com.drstrong.health.cure.controller.api;

import com.drstrong.health.cure.bo.old.NotifyBusinessPayBO;
import com.drstrong.health.cure.service.ICureServicePackOrderService;
import com.drstrong.health.cure.service.handler.ConsultHandler;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 支付回调
 */
@Slf4j
@RestController
@Api(tags = "支付回调")
@RequestMapping("/cure/pay/callback")
public class PayCallbackApi {

    @Autowired
    ConsultHandler consultHandler;
    @Autowired
    ICureServicePackOrderService cureServicePackOrderService;
    /**
     * 问诊支付回调
     * 旧payment调用回调请求时将参数拼接到了url后面，所以不需要@RequestBody注解
     * @param payBO
     * @return
     */
    @RequestMapping("/consult")
    @ApiOperation(value = "问诊支付回调",httpMethod = "POST")
    public String consultPayCallback(NotifyBusinessPayBO payBO) {
        consultHandler.handlePayCallback(payBO);
        return "success";
    }



    @RequestMapping("/consult-bind-post")
    @ApiOperation(value = "问诊支付回调",httpMethod = "POST")
    public String consultPayCallbackBind(@RequestBody NotifyBusinessPayBO payBO) {
        //告知支付成功，发送MQ处理回调业务
//        consultHandler.handlePayCallbackBind(payBO);
        log.info("收到问诊绑定支付回调payBO:{}", payBO);
        consultHandler.sendPayCallback(payBO);
        return "success";
    }

    /**
     * 问诊支付回调
     * 旧payment调用回调请求时将参数拼接到了url后面，所以不需要@RequestBody注解
     * @param payBO
     * @return
     */
    @RequestMapping("/consult-post")
    @ApiOperation(value = "问诊支付回调",httpMethod = "POST")
    public String consultPayCallbackPost(@RequestBody NotifyBusinessPayBO payBO) {
        consultHandler.handlePayCallback(payBO);
        return "success";
    }
    /**
     * 服务包支付成功回调
     * 旧payment调用回调请求时将参数拼接到了url后面，所以不需要@RequestBody注解
     * @param payBO
     * @return
     */
    @RequestMapping(value = "/service-pack")
    @ApiOperation(value = "服务包支付回调",httpMethod = "POST")
    public String servicePackPayCallback(NotifyBusinessPayBO payBO) {
        cureServicePackOrderService.orderPayCallback(payBO);
        return "success";
    }
    /**
     * 服务包支付成功回调
     * 旧payment调用回调请求时将参数拼接到了url后面，所以不需要@RequestBody注解
     * @param payBO
     * @return
     */
    @RequestMapping(value = "/service-pack-post")
    @ApiOperation(value = "服务包支付回调",httpMethod = "POST")
    public String servicePackPayCallbackPost(@RequestBody NotifyBusinessPayBO payBO) {
        cureServicePackOrderService.orderPayCallback(payBO);
        return "success";
    }
}
