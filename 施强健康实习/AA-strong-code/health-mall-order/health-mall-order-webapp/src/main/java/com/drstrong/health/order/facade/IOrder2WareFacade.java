package com.drstrong.health.order.facade;

import com.drstrong.health.ware.model.deposit.OrderPrescriptionVo;
import com.drstrong.health.ware.model.deposit.OrderReceiverVo;

import java.util.List;

/**
 * @ClassName: IOrder2WareFacde
 * @Author:fant
 * @Description: 订单给库存提供的远程接口的facade类
 * @Date:Create in 20:20 2021/12/23
 * @version: v1.0
 */
public interface IOrder2WareFacade {

    void updateOrderPushStatus(String orderSn, Integer pushResult);

    List<OrderPrescriptionVo> getPrescriptionInfo(List<String> orderParentSn, Integer businessType, Long supplierId);

    OrderReceiverVo getReceiverInfo(String orderSn);

    void updateParentOrderStatus(String orderParentSn, Integer afterStatus);
}
