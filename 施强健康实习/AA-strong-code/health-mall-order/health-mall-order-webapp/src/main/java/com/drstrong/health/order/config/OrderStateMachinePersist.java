package com.drstrong.health.order.config;

import com.drstrong.health.order.constants.enums.OrderStatusChangeEnum;
import com.drstrong.health.order.constants.enums.OrderStatusEnum;
import com.drstrong.health.order.model.dto.OrderStatusDTO;
import com.drstrong.health.order.service.IOrderService;
import org.springframework.statemachine.StateMachineContext;
import org.springframework.statemachine.StateMachinePersist;
import org.springframework.statemachine.support.DefaultStateMachineContext;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

import static com.drstrong.health.order.config.OrderStateMachineConfig.MACHINE_ID;

/**
 * @ClassName: OrderStateMachinePersist
 * @Author:fant
 * @Description: 状态机持久化配置
 * @Date:Create in 14:52 2022/1/12
 * @version: v1.0
 */
@Component
public class OrderStateMachinePersist implements StateMachinePersist<OrderStatusEnum, OrderStatusChangeEnum, OrderStatusDTO> {
    @Resource
    private IOrderService orderService;

    @Override
    public void write(StateMachineContext<OrderStatusEnum, OrderStatusChangeEnum> context, OrderStatusDTO order) throws Exception {
        orderService.updateOrderStatusByOrderSn(order);
    }

    @Override
    public StateMachineContext<OrderStatusEnum, OrderStatusChangeEnum> read(OrderStatusDTO order) throws Exception {
        return new DefaultStateMachineContext<>(order.getOrderMachineReadStatus(), null, null, null, null, MACHINE_ID);
    }
}
