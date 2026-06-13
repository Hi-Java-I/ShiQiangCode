package com.drstrong.health.order.model.event;

import org.springframework.context.ApplicationEvent;

import java.io.Serializable;

/**
 * @ClassName: OrderInfoUpdateMongoEvent
 * @Author:fant
 * @Description: 订单修改信息同步至mongodb
 * @Date:Create in 19:15 2021/12/29
 * @version: v1.0
 */
public class OrderUpdateToMongoEvent  extends ApplicationEvent implements Serializable {
    private static final long serialVersionUID = 4565733833007785353L;

    /**
     * Create a new {@code ApplicationEvent}.
     *
     * @param source the object on which the event initially occurred or with
     *               which the event is associated (never {@code null})
     */
    public OrderUpdateToMongoEvent(Object source) {
        super(source);
    }
}
