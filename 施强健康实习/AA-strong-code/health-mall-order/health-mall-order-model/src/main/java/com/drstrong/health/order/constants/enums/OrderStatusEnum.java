package com.drstrong.health.order.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Objects;

/**
 * @ClassName: OrderStatusEnum
 * @Author:fant
 * @Description: 订单状态枚举类
 * @Date:Create in 17:50 2021/12/16
 * @version: v1.0
 */
@Getter
@AllArgsConstructor
public enum OrderStatusEnum implements BaseCode<Integer, String> {

    /**
     * 我的订单列表：查看全部订单使用
     */
    ALL_STATUS(0,"全部"),

    /**
     * 默认状态 - 非业务状态
     */
    DEFAULT(-1,"默认"),

    /**
     * 待支付
     */
    WAIT_PAYMENT(1, "待付款"),
    WAIT_PAYMENT_SUB_WAIT_PAYMENT(11, "待付款（待支付）"),
    WAIT_PAYMENT_SUB_PAYMENT_FAIL(12,"待付款（支付失败）"),
    /**
     * 待发货
     */
    WAIT_DELIVER(2, "待发货"),
    WAIT_DELIVER_SUB_WAIT_CHECK(21,"待审核"),
    WAIT_DELIVER_SUB_AUTO_PASS(22,"自动审核通过，订单待推送"),
    WAIT_DELIVER_SUB_CMS_PASS(23,"人工审核通过，订单待推送"),
    WAIT_DELIVER_SUB_PUSHING_THIRD(24,"订单推送至店铺中"),
    WAIT_DELIVER_SUB_PUSH_SUCCEED(25,"订单推送成功"),
    WAIT_DELIVER_SUB_PUSH_FAILED(26,"订单推送失败"),
    WAIT_DELIVER_SUB_PHARMACY_RECEIVED_SUCCEED(27,"三方药店已接收"),
    WAIT_DELIVER_SUB_PHARMACY_RECEIVED_FAILED(28,"三方药店拒收"),
    /**
     * 待收货
     */
    WAIT_RECEIVING(3, "待收货"),
    WAIT_RECEIVING_SUB_HAS_LOGISTICS(31,"待收货，有物流信息"),
    WAIT_RECEIVING_SUB_HAS_NOT_LOGISTICS(32,"待收货，无物流信息"),
    /**
     * 已完成"
     */
    FINISHED(4, "已完成"),
    FINISHED_SUB_FINISHED(41, "已完成"),

    /**
     * 已取消
     */
    CANCELED(5, "已取消"),
    CANCELED_SUB_AUTO(51,"未支付超时自动取消"),
    CANCELED_SUB_CMS(52,"已支付未下发店铺前取消"),
    CANCELED_SUB_CUSTOMER(53,"未支付用户手动取消"),
    CANCELED_SUB_REFUND_ALL_AMOUNT(54,"已支付下发店铺后全部退货"),
    CANCELED_SUB_REFUND_THIRD_SYSTEM(55,"已取消：三方系统取消"),
    ;
    private Integer code;

    private String name;

    public static String getNameByCode(Integer code) {
        if (Objects.isNull(code)) {
            return "";
        }
        for (OrderStatusEnum value : OrderStatusEnum.values()) {
            if (Objects.equals(value.getCode(), code)) {
                return value.getName();
            }
        }
        return "";
    }

    public static OrderStatusEnum getByCode(Integer code) {
        if (Objects.isNull(code)) {
            return null;
        }
        for (OrderStatusEnum value : OrderStatusEnum.values()) {
            if (Objects.equals(value.getCode(), code)) {
                return value;
            }
        }
        return null;
    }

    public static boolean isWaitPayment(Integer code) {
        return WAIT_PAYMENT.code.equals(code);
    }

    public static boolean isWaitDeliver(Integer code) {
        return WAIT_DELIVER.code.equals(code);
    }

    public static boolean isWaitReceiving(Integer code) {
        return WAIT_RECEIVING.code.equals(code);
    }

    public static boolean isFinished(Integer code) {
        return FINISHED.code.equals(code);
    }

    public static boolean isCanceled(Integer code) {
        return CANCELED.code.equals(code);
    }

    /**
     * 待审核根据子状态判断
     * @param code
     * @return
     */
    public static boolean isToCheck(Integer code) {
        return WAIT_DELIVER_SUB_WAIT_CHECK.code.equals(code);
    }
}