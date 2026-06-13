package com.drstrong.health.order.facade.order;

import com.drstrong.health.order.model.old.prescription.CartPrescriptionDTO;
import com.drstrong.health.order.model.request.CreateOrderRequest;
import com.drstrong.health.order.model.request.order.OrderConfirmReq;
import com.drstrong.health.order.model.vo.OrderConfirmResultVO;

/**
 * 订单核心流程
 *
 * @author liuqiuyi
 * @date 2023/10/31 11:45
 */
public interface IOrderCoreFacade extends IOrderCoreBusinessDetail {


    /**
     * 订单结算
     */
    OrderConfirmResultVO orderConfirm(Long userId, OrderConfirmReq orderConfirmReq, CartPrescriptionDTO cartPrescriptionDTO, Boolean flag);


    /**
     * 提交订单
     */
    String createOrder(OrderConfirmResultVO orderConfirmResultVO, CreateOrderRequest createOrderRequest, Long userId);
}
