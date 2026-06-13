package com.drstrong.health.order.controller.customer;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.order.facade.IOrder2WareFacade;
import com.drstrong.health.order.remote.api.order.Order2WareRemoteApi;
import com.drstrong.health.ware.model.deposit.OrderPrescriptionVo;
import com.drstrong.health.ware.model.deposit.OrderReceiverVo;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @ClassName: Order2WareController
 * @Author:fant
 * @Description: 订单给库存提供的相关接口
 * @Date:Create in 20:12 2021/12/23
 * @version: v1.0
 */
@Validated
@RestController
@RequestMapping("/inner/order/ware")
@Slf4j
@Api(tags = {"v1.0", "order2Ware"}, value = "订单给物流提供的相关接口")
public class Order2WareController implements Order2WareRemoteApi {

    @Resource
    private IOrder2WareFacade order2WareFacade;

    @Override
    public Result<String> updateOrderPushStatus(@NotNull(message = "orderSn 不能为空") @RequestParam("orderSn") String orderSn, @Valid @NotNull(message = "pushResult 不能为空") @RequestParam("pushResult") Integer pushResult) {
        order2WareFacade.updateOrderPushStatus(orderSn, pushResult);
        return Result.success("更新成功!");
    }

    @Override
    public Result<List<OrderPrescriptionVo>> getPrescriptionInfo(@NotNull(message = "orderParentSn 不能为空") @RequestParam("orderParentSn") List<String> orderParentSn, @NotNull(message = "businessType 不能为空") @RequestParam("businessType") Integer businessType, @NotNull(message = "supplierId 不能为空") @RequestParam("supplierId") Long supplierId) {
        return Result.success(order2WareFacade.getPrescriptionInfo(orderParentSn, businessType, supplierId));
    }

    @Override
    public Result<OrderReceiverVo> getReceiverInfo(@NotNull(message = "orderSn 不能为空") @RequestParam("orderSn") String orderSn) {
        return Result.success(order2WareFacade.getReceiverInfo(orderSn));
    }

    @Override
    public Result<String> updateParentOrderStatus(@NotNull(message = "orderParentSn 不能为空") @RequestParam("orderParentSn") String orderParentSn, @NotNull(message = "afterStatus 不能为空") @RequestParam("afterStatus") Integer afterStatus) {
        order2WareFacade.updateParentOrderStatus(orderParentSn,afterStatus);
        return Result.success("父订单状态更新成功!");
    }

}
