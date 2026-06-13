package com.drstrong.health.order.controller.combine;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.order.facade.IOrderLogisticsFacade;
import com.drstrong.health.order.model.response.order.ManualReceiveOrderResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotBlank;

/**
 * 订单物流相关接口
 *
 * @author liuqiuyi
 * @date 2023/11/13 16:37
 */
@RestController
@Slf4j
@Api(value = "订单物流相关接口")
@RequestMapping("/auth/order/logistics")
public class OrderLogisticsController {

    @Resource
    IOrderLogisticsFacade orderLogisticsFacade;

    @ApiOperation(value = "校验是否可以手动确认收货", notes = "患者小程序端手动确认收货的功能，需要校验订单状态")
    @PostMapping("/check-manual-receive-order")
    public Result<ManualReceiveOrderResponse> checkManualReceiveOrder(@NotBlank(message = "订单编号不能为空") @RequestParam("orderSn") String orderSn) {
        ManualReceiveOrderResponse manualReceiveOrderResponse = orderLogisticsFacade.checkManualReceiveOrder(orderSn, UserUtil.getUserId());
        return Result.success(manualReceiveOrderResponse);
    }

    @ApiOperation(value = "手动确认收货", notes = "患者小程序端手动确认收货的功能")
    @PostMapping("/manual-receive-order")
    public Result<ManualReceiveOrderResponse> manualReceiveOrder(@NotBlank(message = "订单编号不能为空") @RequestParam("orderSn") String orderSn) {
        ManualReceiveOrderResponse manualReceiveOrderResponse = orderLogisticsFacade.manualReceiveOrder(orderSn, UserUtil.getUserId());
        return Result.success(manualReceiveOrderResponse);
    }
}
