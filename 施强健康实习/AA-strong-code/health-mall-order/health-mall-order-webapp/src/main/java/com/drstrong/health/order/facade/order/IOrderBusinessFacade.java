package com.drstrong.health.order.facade.order;

import com.drstrong.health.order.model.request.CreateOrderRequest;
import com.drstrong.health.order.model.request.order.OrderConfirmReq;
import com.drstrong.health.order.model.vo.OrderConfirmResultVO;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;

/**
 * 订单业务facade
 * <p/> 不包含订单查询逻辑
 *
 * @author liuqiuyi
 * @date 2023/11/1 10:35
 */
public interface IOrderBusinessFacade {

    /**
     * 订单结算
     */
    OrderConfirmResultVO orderConfirm(OrderConfirmReq orderConfirmReq, Boolean flag);

    /**
     * 提交订单
     */
    String createOrder(CreateOrderRequest createOrderRequest);
}
