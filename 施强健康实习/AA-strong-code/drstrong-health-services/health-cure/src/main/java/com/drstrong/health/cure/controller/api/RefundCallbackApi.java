package com.drstrong.health.cure.controller.api;

import com.drstrong.health.cure.bo.old.NotifyBusinessRefundBO;
import com.drstrong.health.cure.service.handler.ConsultHandler;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@Api(tags = "退款回调")
@RequestMapping("/cure/refund/callback")
public class RefundCallbackApi {

    @Autowired
    ConsultHandler consultHandler;

    /**
     * 问诊订单退款回调
     *
     * @param refundBO
     * @return
     */
    @RequestMapping("/consult")
    @ApiOperation(value = "问诊订单退款回调",httpMethod = "POST")
    public String consultRefundCallback(NotifyBusinessRefundBO refundBO){
        consultHandler.handleRefundCallback(refundBO);
        return "success";
    }

    /**
     * 问诊订单退款回调
     *
     * @param refundBO
     * @return
     */
    @RequestMapping("/consult-post")
    @ApiOperation(value = "问诊订单退款回调",httpMethod = "POST")
    public String consultRefundCallbackPost(@RequestBody NotifyBusinessRefundBO refundBO){
        consultHandler.handleRefundCallback(refundBO);
        return "success";
    }
    /**
     * 服务包退款回调
     *
     * @param refundBO
     * @return
     */
    @RequestMapping("/service-pack")
    @ApiOperation(value = "服务包退款回调",httpMethod = "POST")
    public String servicePackRefundCallback(NotifyBusinessRefundBO refundBO){
        log.info("收到服务包退款回调：{}", refundBO);
        return "success";
    }
    /**
     * 服务包退款回调
     *
     * @param refundBO
     * @return
     */
    @RequestMapping("/service-pack-post")
    @ApiOperation(value = "服务包退款回调",httpMethod = "POST")
    public String servicePackRefundCallbackPost(@RequestBody NotifyBusinessRefundBO refundBO){
        log.info("收到服务包退款回调：{}", refundBO);
        return "success";
    }
}
