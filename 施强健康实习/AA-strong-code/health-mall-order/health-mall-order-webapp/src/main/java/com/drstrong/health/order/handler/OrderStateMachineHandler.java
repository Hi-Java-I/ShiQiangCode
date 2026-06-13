package com.drstrong.health.order.handler;

import com.drstrong.health.order.constants.enums.OrderStatusChangeEnum;
import com.drstrong.health.order.constants.enums.OrderStatusEnum;
import com.drstrong.health.order.model.dto.OrderStatusDTO;
import com.drstrong.health.order.mq.OrderOperateHandler;
import com.drstrong.health.order.mq.model.event.SyncOrderInfoToMongoEvent;
import com.drstrong.health.order.service.IOrderService;
import com.drstrong.health.order.utils.RedisKeyUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.klock.annotation.Dlock;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.messaging.Message;
import org.springframework.statemachine.StateMachine;
import org.springframework.statemachine.config.StateMachineFactory;
import org.springframework.statemachine.persist.StateMachinePersister;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

import static com.drstrong.health.order.config.OrderStateMachineConfig.STATE_MACHINE_ID;

/**
 * @ClassName: OrderStateMachineHandler
 * @Author:fant
 * @Description: 状态机send处理类
 * @Date:Create in 19:28 2022/1/12
 * @version: v1.0
 */
@Component
@Slf4j
public class OrderStateMachineHandler {

    @Resource
    private StateMachineFactory<OrderStatusEnum, OrderStatusChangeEnum> orderStateMachineFactory;

    @Resource(name = "orderPersister")
    private StateMachinePersister<OrderStatusEnum, OrderStatusChangeEnum, OrderStatusDTO> persister;

    @Resource
    private ApplicationEventPublisher applicationEventPublisher;

    @Resource
    private OrderOperateHandler orderOperateHandler;

    @Resource
    private IOrderService orderService;

    /**
     * @param message
     * @param order
     * @param lockOrderSn
     * @return
     */
    @Dlock(prefix = RedisKeyUtils.ORDER_UPDATE_LOCK, name = "#lockOrderSn", waitTime = 0, leaseTime = 3)
    public boolean sendEventSuccess(Message<OrderStatusChangeEnum> message, OrderStatusDTO order, String lockOrderSn) {
        boolean result = false;
        StateMachine<OrderStatusEnum, OrderStatusChangeEnum> orderStateMachine = null;
        try {
            orderStateMachine = orderStateMachineFactory.getStateMachine(STATE_MACHINE_ID);
            log.info("orderStateMachine start id:{}", orderStateMachine.getId());
            orderStateMachine.start();
            //尝试恢复状态机状态
            persister.restore(orderStateMachine, order);
            result = orderStateMachine.sendEvent(message);
            if (result) {
                //持久化状态机状态
                persister.persist(orderStateMachine, order);
                //修改信息同步至Mongodb
                for (String orderSn : order.getOrderSns()) {
                    SyncOrderInfoToMongoEvent.OrderMongoInfo orderMongoInfo = SyncOrderInfoToMongoEvent.OrderMongoInfo.builder()
                            .orderDO(orderService.getByOrderSn(orderSn))
                            .build();
                    applicationEventPublisher.publishEvent(new SyncOrderInfoToMongoEvent(orderMongoInfo));
                }
                //发送操作日志
                orderOperateHandler.sendOperateAfterEvent(order);
            }
            log.info("orderStateMachine end id:{},orderSn:{},StateMachineResult:{}", orderStateMachine.getId(), lockOrderSn, result);
        } catch (Throwable e) {
            log.error("orderStateMachine updateState is error,orderSn:{}", lockOrderSn, e);
        } finally {
            if (null != orderStateMachine) {
                orderStateMachine.stop();
            }
        }
        return result;
    }
}
