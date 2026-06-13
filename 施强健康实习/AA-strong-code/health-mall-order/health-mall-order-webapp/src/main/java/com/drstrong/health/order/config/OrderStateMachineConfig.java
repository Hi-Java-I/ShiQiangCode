package com.drstrong.health.order.config;

import com.drstrong.health.order.constants.enums.OrderStatusChangeEnum;
import com.drstrong.health.order.constants.enums.OrderStatusEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.statemachine.config.EnableStateMachineFactory;
import org.springframework.statemachine.config.EnumStateMachineConfigurerAdapter;
import org.springframework.statemachine.config.builders.StateMachineStateConfigurer;
import org.springframework.statemachine.config.builders.StateMachineTransitionConfigurer;

import java.util.EnumSet;

/**
 * @ClassName: OrderStateMachineBuilder
 * @Author:fant
 * @Description: 订单状态机构建配置类
 * @Date:Create in 14:08 2022/1/12
 * @version: v1.0
 */
@Slf4j
@Configuration
@EnableStateMachineFactory(name = "orderStateMachineFactory")
public class OrderStateMachineConfig extends EnumStateMachineConfigurerAdapter<OrderStatusEnum, OrderStatusChangeEnum> {

    public static final String MACHINE_ID = "orderStateMachineId";

    public static final String STATE_MACHINE_ID = "orderStateMachine";

    /**
     * 配置状态
     *
     * @param states
     * @throws Exception
     */
    @Override
    public void configure(StateMachineStateConfigurer<OrderStatusEnum, OrderStatusChangeEnum> states) throws Exception {
        states
                .withStates()
                .initial(OrderStatusEnum.WAIT_PAYMENT_SUB_WAIT_PAYMENT)
                .states(EnumSet.allOf(OrderStatusEnum.class));
    }

    /**
     * 配置状态转换事件关系
     * @param transitions
     * @throws Exception
     */
    @Override
    public void configure(StateMachineTransitionConfigurer<OrderStatusEnum, OrderStatusChangeEnum> transitions) throws Exception {
        transitions
                .withExternal()
                //支付：待支付->待审核
                .source(OrderStatusEnum.WAIT_PAYMENT).target(OrderStatusEnum.WAIT_DELIVER_SUB_WAIT_CHECK)
                .event(OrderStatusChangeEnum.PAYED)
                .and().withExternal()
                //支付：待支付->完成
                .source(OrderStatusEnum.WAIT_PAYMENT).target(OrderStatusEnum.FINISHED_SUB_FINISHED)
                .event(OrderStatusChangeEnum.FINISH_DIRECTLY)
                .and().withExternal()
                //支付失败：待支付->支付失败
                .source(OrderStatusEnum.WAIT_PAYMENT_SUB_WAIT_PAYMENT).target(OrderStatusEnum.WAIT_PAYMENT_SUB_PAYMENT_FAIL)
                .event(OrderStatusChangeEnum.PAYED_FAIL)
                .and().withExternal()
                //自动审核：待审核->自动审核通过，订单待推送
                .source(OrderStatusEnum.WAIT_DELIVER_SUB_WAIT_CHECK).target(OrderStatusEnum.WAIT_DELIVER_SUB_AUTO_PASS)
                .event(OrderStatusChangeEnum.AUTO_PASS)
                .and().withExternal()
                //自动审核通过到订单推送中：自动审核通过，订单待推送->订单推送至店铺中
                .source(OrderStatusEnum.WAIT_DELIVER_SUB_AUTO_PASS).target(OrderStatusEnum.WAIT_DELIVER_SUB_PUSHING_THIRD)
                .event(OrderStatusChangeEnum.AUTO_PASS_2_PUSHING)
                .and().withExternal()
                //手动审核:待审核->人工审核通过，订单待推送
                .source(OrderStatusEnum.WAIT_DELIVER_SUB_WAIT_CHECK).target(OrderStatusEnum.WAIT_DELIVER_SUB_CMS_PASS)
                .event(OrderStatusChangeEnum.CMS_PASS)
                .and().withExternal()
                //手动审核通过到订单推送中:人工审核通过，订单待推送->订单推送至店铺中
                .source(OrderStatusEnum.WAIT_DELIVER_SUB_CMS_PASS).target(OrderStatusEnum.WAIT_DELIVER_SUB_PUSHING_THIRD)
                .event(OrderStatusChangeEnum.CMS_PASS_2_PUSHING)
                .and().withExternal()
                //订单推送失败到订单推送中:订单推送失败->订单推送至店铺中
                .source(OrderStatusEnum.WAIT_DELIVER_SUB_PUSH_FAILED).target(OrderStatusEnum.WAIT_DELIVER_SUB_PUSHING_THIRD)
                .event(OrderStatusChangeEnum.PUSS_FAIL_2_PUSHING)
                .and().withExternal()
                //客服手动取消:(待审核，自动审核通过，订单待推送，人工审核通过，订单待推送，订单推送失败，三方药店拒收)->已支付未下发店铺前取消
                .source(OrderStatusEnum.WAIT_DELIVER_SUB_WAIT_CHECK).target(OrderStatusEnum.CANCELED_SUB_CMS)
                .event(OrderStatusChangeEnum.CMS_CANCELED)
                .and().withExternal()
                .source(OrderStatusEnum.WAIT_DELIVER_SUB_AUTO_PASS).target(OrderStatusEnum.CANCELED_SUB_CMS)
                .event(OrderStatusChangeEnum.CMS_CANCELED)
                .and().withExternal()
                .source(OrderStatusEnum.WAIT_DELIVER_SUB_CMS_PASS).target(OrderStatusEnum.CANCELED_SUB_CMS)
                .event(OrderStatusChangeEnum.CMS_CANCELED)
                .and().withExternal()
                .source(OrderStatusEnum.WAIT_DELIVER_SUB_PUSH_FAILED).target(OrderStatusEnum.CANCELED_SUB_CMS)
                .event(OrderStatusChangeEnum.CMS_CANCELED)
                .and().withExternal()
                .source(OrderStatusEnum.WAIT_DELIVER_SUB_PHARMACY_RECEIVED_FAILED).target(OrderStatusEnum.CANCELED_SUB_CMS)
                .event(OrderStatusChangeEnum.CMS_CANCELED)
                .and().withExternal()
                .source(OrderStatusEnum.CANCELED_SUB_REFUND_THIRD_SYSTEM).target(OrderStatusEnum.CANCELED_SUB_CMS)
                .event(OrderStatusChangeEnum.CMS_CANCELED)
                .and().withExternal()
                //自动取消：待付款->未支付超时自动取消
                .source(OrderStatusEnum.WAIT_PAYMENT).target(OrderStatusEnum.CANCELED_SUB_AUTO)
                .event(OrderStatusChangeEnum.AUTO_CANCELED)
                .and().withExternal()
                //推送成功：订单推送至店铺中->订单推送成功
                .source(OrderStatusEnum.WAIT_DELIVER_SUB_PUSHING_THIRD).target(OrderStatusEnum.WAIT_DELIVER_SUB_PUSH_SUCCEED)
                .event(OrderStatusChangeEnum.PUSS_SUCCESS)
                .and().withExternal()
                //推送成功：订单推送至店铺失败->订单推送成功
                .source(OrderStatusEnum.WAIT_DELIVER_SUB_PUSH_FAILED).target(OrderStatusEnum.WAIT_DELIVER_SUB_PUSH_SUCCEED)
                .event(OrderStatusChangeEnum.PUSS_SUCCESS)
                .and().withExternal()
                //订单推送成功到药房(药房接受):订单推送成功->三方药店已接收
                .source(OrderStatusEnum.WAIT_DELIVER_SUB_PUSH_SUCCEED).target(OrderStatusEnum.WAIT_DELIVER_SUB_PHARMACY_RECEIVED_SUCCEED)
                .event(OrderStatusChangeEnum.PUSS_SUCCESS_2_PHARMACY)
                .and().withExternal()
                //订单推送成功到待收货:订单推送成功->待收货，有物流信息
                .source(OrderStatusEnum.WAIT_DELIVER_SUB_PUSH_SUCCEED).target(OrderStatusEnum.WAIT_RECEIVING_SUB_HAS_LOGISTICS)
                .event(OrderStatusChangeEnum.PUSS_SUCCESS_2_WAIT_RECEIVING)
                .and().withExternal()
                //订单推送成功到三方订单取消:订单推送成功->药房接收成功到三方订单取消
                .source(OrderStatusEnum.WAIT_DELIVER_SUB_PUSH_SUCCEED).target(OrderStatusEnum.CANCELED_SUB_REFUND_THIRD_SYSTEM)
                .event(OrderStatusChangeEnum.PHARMACY_SUCCESS_2_SUPPLIER_CANCEL)
                .and().withExternal()
                //推送失败：推送三方系统中->订单推送失败
                .source(OrderStatusEnum.WAIT_DELIVER_SUB_PUSHING_THIRD).target(OrderStatusEnum.WAIT_DELIVER_SUB_PUSH_FAILED)
                .event(OrderStatusChangeEnum.PUSS_FAIL)
                .and().withExternal()
                //药房接收成功到待收货:三方药店已接收->待收货，有物流信息
                .source(OrderStatusEnum.WAIT_DELIVER_SUB_PHARMACY_RECEIVED_SUCCEED).target(OrderStatusEnum.WAIT_RECEIVING_SUB_HAS_LOGISTICS)
                .event(OrderStatusChangeEnum.PHARMACY_SUCCESS_2_WAIT_RECEIVING)
                .and().withExternal()
                //用户取消:待付款->未支付用户手动取消
                .source(OrderStatusEnum.WAIT_PAYMENT).target(OrderStatusEnum.CANCELED_SUB_CUSTOMER)
                .event(OrderStatusChangeEnum.CUSTOMER_CANCEL)
                .and().withExternal()
                //物流签收或者超过15天自动签收:待收货，无物流信息->已完成
                .source(OrderStatusEnum.WAIT_RECEIVING_SUB_HAS_NOT_LOGISTICS).target(OrderStatusEnum.FINISHED_SUB_FINISHED)
                .event(OrderStatusChangeEnum.RECEIVED)
                .and().withExternal()
                //物流签收或者超过15天自动签收:待收货，有物流信息->已完成
                .source(OrderStatusEnum.WAIT_RECEIVING_SUB_HAS_LOGISTICS).target(OrderStatusEnum.FINISHED_SUB_FINISHED)
                .event(OrderStatusChangeEnum.RECEIVED);
    }


}
