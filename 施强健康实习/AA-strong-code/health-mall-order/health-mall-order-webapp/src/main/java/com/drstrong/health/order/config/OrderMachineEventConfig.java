package com.drstrong.health.order.config;

import com.drstrong.health.order.annotation.OrderStatesOnTransition;
import com.drstrong.health.order.constants.constant.OrderConstant;
import com.drstrong.health.order.constants.enums.OrderStatusChangeEnum;
import com.drstrong.health.order.constants.enums.PayStatusEnum;
import com.drstrong.health.order.model.dto.OrderStatusDTO;
import com.drstrong.health.payment.mq.model.PayNotifyBusinessMsg;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.Message;
import org.springframework.statemachine.annotation.WithStateMachine;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

import static com.drstrong.health.order.config.OrderStateMachineConfig.MACHINE_ID;
import static com.drstrong.health.order.constants.enums.OrderStatusEnum.*;

/**
 * @ClassName: OrderStatusListener
 * @Author:fant
 * @Description: 订单状态监听器
 * @Date:Create in 15:48 2021/12/20
 * @version: v1.0
 */
@Component("orderMachineEventConfig")
@WithStateMachine(id = MACHINE_ID)
@Slf4j
public class OrderMachineEventConfig {

    /**
     * 支付
     * 待支付  ->  待客服审核
     *
     * @param message
     * @return
     */
    @OrderStatesOnTransition(source = WAIT_PAYMENT, target = WAIT_DELIVER_SUB_WAIT_CHECK)
    public boolean payTransition(Message<OrderStatusChangeEnum> message) {
        OrderStatusDTO order = (OrderStatusDTO) message.getHeaders().get("order");
        log.info("待支付->待客服审核开始处理order:{}", order);
        if (null == order) {
            return false;
        }
        order.setAfterOrderParentStatus(WAIT_DELIVER);
        order.setAfterOrderSubStatus(WAIT_DELIVER_SUB_WAIT_CHECK);
        PayNotifyBusinessMsg payMessage = order.getPayMessage();
        order.setOrderPayStatus(OrderConstant.PAY_SUCCEED.equals(payMessage.getPayStatus()) ? PayStatusEnum.HAVE_PAID.getCode() : PayStatusEnum.NOT_PAID.getCode());
        order.setChangedAt(LocalDateTime.now());
        log.info("待支付->待客服审核处理成功，状态机反馈信息：" + message.getHeaders().toString());
        return true;
    }

    /**
     * 支付失败
     * 待支付  ->  支付失败
     *
     * @param message
     * @return
     */
    @OrderStatesOnTransition(source = WAIT_PAYMENT_SUB_WAIT_PAYMENT, target = WAIT_PAYMENT_SUB_PAYMENT_FAIL)
    public boolean payFailTransition(Message<OrderStatusChangeEnum> message) {
        OrderStatusDTO order = (OrderStatusDTO) message.getHeaders().get("order");
        log.info("待支付->支付失败order:{}", order);
        if (null == order) {
            return false;
        }
        order.setAfterOrderParentStatus(WAIT_PAYMENT);
        order.setAfterOrderSubStatus(WAIT_PAYMENT_SUB_PAYMENT_FAIL);
        PayNotifyBusinessMsg payMessage = order.getPayMessage();
        order.setOrderPayStatus(OrderConstant.PAY_SUCCEED.equals(payMessage.getPayStatus()) ? PayStatusEnum.HAVE_PAID.getCode() : PayStatusEnum.NOT_PAID.getCode());
        order.setChangedAt(LocalDateTime.now());
        log.info("待支付->支付失败，状态机反馈信息：" + message.getHeaders().toString());
        return true;
    }

    /**
     * 自动审核
     * 待审核  ->  自动审核通过
     *
     * @return
     */
    @OrderStatesOnTransition(source = WAIT_DELIVER_SUB_WAIT_CHECK, target = WAIT_DELIVER_SUB_AUTO_PASS)
    public boolean autoCheckTransition(Message<OrderStatusChangeEnum> message) {
        OrderStatusDTO order = (OrderStatusDTO) message.getHeaders().get("order");
        log.info("待审核->自动审核通过order:{}", order);
        if (null == order) {
            return false;
        }
        order.setAfterOrderParentStatus(WAIT_DELIVER);
        order.setAfterOrderSubStatus(WAIT_DELIVER_SUB_AUTO_PASS);
        order.setChangedAt(LocalDateTime.now());
        log.info("待审核->自动审核通过，状态机反馈信息：" + message.getHeaders().toString());
        return true;
    }

    /**
     * 手动通过
     * 待客服审核  ->  客服手动通过
     *
     * @return
     */
    @OrderStatesOnTransition(source = WAIT_DELIVER_SUB_WAIT_CHECK, target = WAIT_DELIVER_SUB_CMS_PASS)
    public boolean cmsCheckTransition(Message<OrderStatusChangeEnum> message) {
        OrderStatusDTO order = (OrderStatusDTO) message.getHeaders().get("order");
        log.info("待客服审核->客服手动通过order:{}", order);
        if (null == order) {
            return false;
        }
        order.setAfterOrderParentStatus(WAIT_DELIVER);
        order.setAfterOrderSubStatus(WAIT_DELIVER_SUB_CMS_PASS);
        order.setChangedAt(LocalDateTime.now());
        log.info("待审核->客服手动通过处理成功，状态机反馈信息：" + message.getHeaders().toString());
        return true;
    }

    /**
     * 手动取消
     * 待客服审核  ->  客服手动取消
     *
     * @return
     */
    @OrderStatesOnTransition(source = {WAIT_DELIVER_SUB_WAIT_CHECK, WAIT_DELIVER_SUB_AUTO_PASS, WAIT_DELIVER_SUB_CMS_PASS, WAIT_DELIVER_SUB_PUSH_FAILED, WAIT_DELIVER_SUB_PHARMACY_RECEIVED_FAILED, CANCELED_SUB_REFUND_THIRD_SYSTEM}, target = CANCELED_SUB_CMS)
    public boolean cmsCanceledTransition(Message<OrderStatusChangeEnum> message) {
        OrderStatusDTO order = (OrderStatusDTO) message.getHeaders().get("order");
        log.info("待客服审核->客服手动取消order:{}", order);
        if (null == order) {
            return false;
        }
        order.setAfterOrderParentStatus(CANCELED);
        order.setAfterOrderSubStatus(CANCELED_SUB_CMS);
        order.setChangedAt(LocalDateTime.now());
        log.info("待审核->客服手动取消处理成功，状态机反馈信息：" + message.getHeaders().toString());
        return true;
    }

    /**
     * 自动取消
     * 待审核  ->  系统自动取消
     *
     * @return
     */
    @OrderStatesOnTransition(source = WAIT_PAYMENT, target = CANCELED_SUB_AUTO)
    public boolean autoCancelTransition(Message<OrderStatusChangeEnum> message) {
        OrderStatusDTO order = (OrderStatusDTO) message.getHeaders().get("order");
        log.info("待审核->系统自动取消order:{}", order);
        if (null == order) {
            return false;
        }
        order.setAfterOrderParentStatus(CANCELED);
        order.setAfterOrderSubStatus(CANCELED_SUB_AUTO);
        order.setChangedAt(LocalDateTime.now());
        log.info("待审核->系统自动取消处理成功，状态机反馈信息：" + message.getHeaders().toString());
        return true;
    }

    /**
     * 推送成功
     * 推送三方系统中  ->  推送订单成功
     *
     * @return
     */
    @OrderStatesOnTransition(source = {WAIT_DELIVER_SUB_PUSHING_THIRD, WAIT_DELIVER_SUB_PUSH_FAILED}, target = WAIT_DELIVER_SUB_PUSH_SUCCEED)
    public boolean pushSuccessTransition(Message<OrderStatusChangeEnum> message) {
        OrderStatusDTO order = (OrderStatusDTO) message.getHeaders().get("order");
        log.info("推送三方系统中->推送订单成功order:{}", order);
        if (null == order) {
            return false;
        }
        order.setAfterOrderParentStatus(WAIT_DELIVER);
        order.setAfterOrderSubStatus(WAIT_DELIVER_SUB_PUSH_SUCCEED);
        order.setChangedAt(LocalDateTime.now());
        log.info("推送三方系统中->推送订单成功处理成功，状态机反馈信息：" + message.getHeaders().toString());
        return true;
    }

    /**
     * 推送失败
     * 推送三方系统中  ->  推送订单失败
     *
     * @return
     */
    @OrderStatesOnTransition(source = WAIT_DELIVER_SUB_PUSHING_THIRD, target = WAIT_DELIVER_SUB_PUSH_FAILED)
    public boolean pushFailTransition(Message<OrderStatusChangeEnum> message) {
        OrderStatusDTO order = (OrderStatusDTO) message.getHeaders().get("order");
        log.info("推送三方系统中->推送订单失败order:{}", order);
        if (null == order) {
            return false;
        }
        order.setAfterOrderParentStatus(WAIT_DELIVER);
        order.setAfterOrderSubStatus(WAIT_DELIVER_SUB_PUSH_FAILED);
        order.setChangedAt(LocalDateTime.now());
        log.info("推送三方系统中->推送订单失败处理成功，状态机反馈信息：" + message.getHeaders().toString());
        return true;
    }

    /**
     * 药房接收
     * 推送订单成功  ->  三方药店已接收
     *
     * @return
     */
    @OrderStatesOnTransition(source = WAIT_DELIVER_SUB_PUSH_SUCCEED, target = WAIT_DELIVER_SUB_PHARMACY_RECEIVED_SUCCEED)
    public boolean pharmacyReception(Message<OrderStatusChangeEnum> message) {
        OrderStatusDTO order = (OrderStatusDTO) message.getHeaders().get("order");
        log.info("推送订单成功->三方药店已接收order:{}", order);
        if (null == order) {
            return false;
        }
        order.setAfterOrderParentStatus(WAIT_DELIVER);
        order.setAfterOrderSubStatus(WAIT_DELIVER_SUB_PHARMACY_RECEIVED_SUCCEED);
        order.setChangedAt(LocalDateTime.now());
        log.info("推送订单成功->三方药店已接收 处理成功，状态机反馈信息：" + message.getHeaders().toString());
        return true;
    }

    /**
     * 三方取消订单
     * 推送订单成功  ->  已取消：三方系统取消
     *
     * @return
     */
    @OrderStatesOnTransition(source = WAIT_DELIVER_SUB_PUSH_SUCCEED, target = CANCELED_SUB_REFUND_THIRD_SYSTEM)
    public boolean pharmacyCancel(Message<OrderStatusChangeEnum> message) {
        OrderStatusDTO order = (OrderStatusDTO) message.getHeaders().get("order");
        log.info("推送订单成功->三方药店已接收order:{}", order);
        if (null == order) {
            return false;
        }
        order.setAfterOrderParentStatus(WAIT_DELIVER);
        order.setAfterOrderSubStatus(CANCELED_SUB_REFUND_THIRD_SYSTEM);
        order.setChangedAt(LocalDateTime.now());
        log.info("推送订单成功->已取消：三方系统取消 处理成功，状态机反馈信息：" + message.getHeaders().toString());
        return true;
    }

    /**
     * 订单发货（天江）
     * 药房接收成功  ->  待收货
     *
     * @return
     */
    @OrderStatesOnTransition(source = WAIT_DELIVER_SUB_PHARMACY_RECEIVED_SUCCEED, target = WAIT_RECEIVING_SUB_HAS_LOGISTICS)
    public boolean deliveryOrderByTj(Message<OrderStatusChangeEnum> message) {
        OrderStatusDTO order = (OrderStatusDTO) message.getHeaders().get("order");
        log.info("药房接收成功->待收货order:{}", order);
        if (null == order) {
            return false;
        }
        order.setAfterOrderParentStatus(WAIT_RECEIVING);
        order.setAfterOrderSubStatus(WAIT_RECEIVING_SUB_HAS_LOGISTICS);
        order.setChangedAt(LocalDateTime.now());
        log.info("药房接收成功->待收货 处理成功，状态机反馈信息：" + message.getHeaders().toString());
        return true;
    }

    /**
     * 推送订单
     * 手动审核通过  ->  订单推送中
     *
     * @return
     */
    @OrderStatesOnTransition(source = WAIT_DELIVER_SUB_CMS_PASS, target = WAIT_DELIVER_SUB_PUSHING_THIRD)
    public boolean cmsPushIng(Message<OrderStatusChangeEnum> message) {
        OrderStatusDTO order = (OrderStatusDTO) message.getHeaders().get("order");
        log.info("手动审核通过->订单推送中order:{}", order);
        if (null == order) {
            return false;
        }
        order.setAfterOrderParentStatus(WAIT_DELIVER);
        order.setAfterOrderSubStatus(WAIT_DELIVER_SUB_PUSHING_THIRD);
        order.setChangedAt(LocalDateTime.now());
        log.info("手动审核通过->订单推送中处理成功，状态机反馈信息：" + message.getHeaders().toString());
        return true;
    }

    /**
     * 推送订单
     * 自动审核通过  ->  订单推送中
     *
     * @return
     */
    @OrderStatesOnTransition(source = WAIT_DELIVER_SUB_AUTO_PASS, target = WAIT_DELIVER_SUB_PUSHING_THIRD)
    public boolean autoPushIng(Message<OrderStatusChangeEnum> message) {
        OrderStatusDTO order = (OrderStatusDTO) message.getHeaders().get("order");
        log.info("自动审核通过->订单推送中order:{}", order);
        if (null == order) {
            return false;
        }
        order.setAfterOrderParentStatus(WAIT_DELIVER);
        order.setAfterOrderSubStatus(WAIT_DELIVER_SUB_PUSHING_THIRD);
        order.setChangedAt(LocalDateTime.now());
        log.info("自动审核通过->订单推送中处理成功，状态机反馈信息：" + message.getHeaders().toString());
        return true;
    }

    /**
     * 推送订单
     * 推送订单失败  ->  订单推送中
     *
     * @return
     */
    @OrderStatesOnTransition(source = WAIT_DELIVER_SUB_PUSH_FAILED, target = WAIT_DELIVER_SUB_PUSHING_THIRD)
    public boolean pushFailPushIng(Message<OrderStatusChangeEnum> message) {
        OrderStatusDTO order = (OrderStatusDTO) message.getHeaders().get("order");
        log.info("推送订单失败->订单推送中order:{}", order);
        if (null == order) {
            return false;
        }
        order.setAfterOrderParentStatus(WAIT_DELIVER);
        order.setAfterOrderSubStatus(WAIT_DELIVER_SUB_PUSHING_THIRD);
        order.setChangedAt(LocalDateTime.now());
        log.info("推送订单失败->订单推送中 处理成功，状态机反馈信息：" + message.getHeaders().toString());
        return true;
    }

    /**
     * 订单发货
     * 推送订单成功  ->  待收货
     *
     * @return
     */
    @OrderStatesOnTransition(source = WAIT_DELIVER_SUB_PUSH_SUCCEED, target = WAIT_RECEIVING_SUB_HAS_LOGISTICS)
    public boolean deliveryOrder(Message<OrderStatusChangeEnum> message) {
        OrderStatusDTO order = (OrderStatusDTO) message.getHeaders().get("order");
        log.info("推送订单成功->待收货order:{}", order);
        if (null == order) {
            return false;
        }
        order.setAfterOrderParentStatus(WAIT_RECEIVING);
        order.setAfterOrderSubStatus(WAIT_RECEIVING_SUB_HAS_LOGISTICS);
        order.setChangedAt(LocalDateTime.now());
        log.info("推送订单成功->待收货 处理成功，状态机反馈信息：" + message.getHeaders().toString());
        return true;
    }

    /**
     * 三方系统取消
     * 订单推送成功  ->  取消（三方系统取消订单）
     *
     * @return
     */
    @OrderStatesOnTransition(source = WAIT_DELIVER_SUB_PUSH_SUCCEED, target = CANCELED_SUB_REFUND_THIRD_SYSTEM)
    public boolean thirdCancelOrder(Message<OrderStatusChangeEnum> message) {
        OrderStatusDTO order = (OrderStatusDTO) message.getHeaders().get("order");
        log.info("订单推送成功->取消（三方系统取消订单）order:{}", order);
        if (null == order) {
            return false;
        }
        order.setAfterOrderParentStatus(CANCELED);
        order.setAfterOrderSubStatus(CANCELED_SUB_REFUND_THIRD_SYSTEM);
        order.setChangedAt(LocalDateTime.now());
        log.info("推送成功->三方系统取消订单，状态机反馈信息：" + message.getHeaders().toString());
        return true;
    }

    /**
     * 用户取消订单
     * 订单待支付  ->  取消（用户取消订单）
     *
     * @return
     */
    @OrderStatesOnTransition(source = WAIT_PAYMENT, target = CANCELED_SUB_CUSTOMER)
    public boolean customerCancelOrder(Message<OrderStatusChangeEnum> message) {
        OrderStatusDTO order = (OrderStatusDTO) message.getHeaders().get("order");
        log.info("订单待支付->取消（用户取消订单）order:{}", order);
        if (null == order) {
            return false;
        }
        order.setAfterOrderParentStatus(CANCELED);
        order.setAfterOrderSubStatus(CANCELED_SUB_CUSTOMER);
        order.setChangedAt(LocalDateTime.now());
        log.info("订单待支付->用户取消订单处理成功，状态机反馈信息：" + message.getHeaders().toString());
        return true;
    }

    /**
     * 物流签收或者超过15天自动签收
     * 待收货  ->  已完成
     *
     * @return
     */
    @OrderStatesOnTransition(source = {WAIT_RECEIVING_SUB_HAS_LOGISTICS, WAIT_RECEIVING_SUB_HAS_NOT_LOGISTICS}, target = FINISHED_SUB_FINISHED)
    public boolean receivedOrder(Message<OrderStatusChangeEnum> message) {
        OrderStatusDTO order = (OrderStatusDTO) message.getHeaders().get("order");
        log.info("待收货->已完成order:{}", order);
        if (null == order) {
            return false;
        }
        order.setAfterOrderParentStatus(FINISHED);
        order.setAfterOrderSubStatus(FINISHED_SUB_FINISHED);
        order.setChangedAt(LocalDateTime.now());
        log.info("待收货->已完成处理成功，状态机反馈信息：" + message.getHeaders().toString());
        return true;
    }

}
