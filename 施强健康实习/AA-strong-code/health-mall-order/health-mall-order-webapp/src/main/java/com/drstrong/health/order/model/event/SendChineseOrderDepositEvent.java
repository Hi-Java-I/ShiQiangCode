package com.drstrong.health.order.model.event;

import org.springframework.context.ApplicationEvent;

import java.io.Serializable;

/**
 * @ClassName: SendChineseOrderDepositEvent
 * @Author:lsx
 * @Description: 同步中药订单处方信息到三方
 * @Date:Create in 19:15 2021/12/29
 * @version: v1.0
 */
public class SendChineseOrderDepositEvent extends ApplicationEvent implements Serializable {
    private static final long serialVersionUID = 4565733833007785353L;

    /**
     * Create a new {@code ApplicationEvent}.
     *
     * @param source the object on which the event initially occurred or with
     *               which the event is associated (never {@code null})
     */
    public SendChineseOrderDepositEvent(Object source) {
        super(source);
    }
}
