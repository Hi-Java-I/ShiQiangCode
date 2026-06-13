package com.drstrong.health.order.remote.api.order;


import com.drstrong.health.common.model.Result;
import com.drstrong.health.ware.model.deposit.OrderPrescriptionVo;
import com.drstrong.health.ware.model.deposit.OrderReceiverVo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;


/**
 * @ClassName: Order2WareRemoteApi
 * @Author:fant
 * @Description: 健康商城-订单给物流提供的远程接口
 * @Date:Create in 20:08 2021/12/23
 * @version: v1.0
 */
@FeignClient(value = "health-mall-order", path = "/inner/order/ware")
public interface Order2WareRemoteApi {

    /**
     * 修改订单推送三方系统的状态
     *
     * @param orderSn    订单编号orderSn
     * @param pushResult 订单推送结果，0：成功，1失败
     * @return
     */
    @GetMapping("/push/status/update")
    Result<String> updateOrderPushStatus(@NotNull(message = "orderSn 不能为空") @RequestParam("orderSn") String orderSn, @Valid @NotNull(message = "pushResult 不能为空") @RequestParam("pushResult") Integer pushResult);


    /**
     * 批量获取处方订单信息
     *
     * @param orderParentSn 父订单编号
     * @param businessType  处方类型，处方类型，1-西药 2-中药 3-健康辅助方
     * @return
     */
    @GetMapping("/get/prescription/info")
    Result<List<OrderPrescriptionVo>> getPrescriptionInfo(@NotNull(message = "orderParentSn 不能为空") @RequestParam("orderParentSn") List<String> orderParentSn,
                                                          @NotNull(message = "businessType 不能为空") @RequestParam("businessType") Integer businessType,
                                                          @NotNull(message = "supplierId 不能为空") @RequestParam("supplierId") Long supplierId);

    /**
     * 获取收货人信息
     *
     * @param orderSn 订单编号
     * @return
     */
    @GetMapping("/get/receiver/info")
    Result<OrderReceiverVo> getReceiverInfo(@NotNull(message = "orderSn 不能为空") @RequestParam("orderSn") String orderSn);

    /**
     * 更新父订单状态
     *
     * @param orderParentSn    父订单编号
     * @param afterStatus 待更新状态
     * @return
     */
    @GetMapping("/update/parent/order/status")
    Result<String> updateParentOrderStatus(@NotNull(message = "orderParentSn 不能为空") @RequestParam("orderParentSn") String orderParentSn, @NotNull(message = "afterStatus 不能为空") @RequestParam("afterStatus") Integer afterStatus);

}
