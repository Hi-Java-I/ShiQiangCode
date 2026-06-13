package com.drstrong.health.order.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;

/**
 * @ClassName: OrderStatusChangeEnum
 * @Author:fant
 * @Description: 订单状态改变事件
 * @Date:Create in 14:49 2021/12/20
 * @version: v1.0
 */
@Getter
@AllArgsConstructor
public enum OrderStatusChangeEnum implements BaseCode<Integer, String> {
    /**
     * 支付
     */
    PAYED(1, "支付"),
    PAYED_FAIL(2, "支付失败"),
    CMS_PASS(3, "客服审核通过"),
    AUTO_PASS(4, "系统自动审核通过"),
    CMS_CANCELED(5, "客服手动取消"),
    AUTO_CANCELED(6, "系统自动取消"),
    PUSS_SUCCESS(7, "订单推送成功"),
    PUSS_FAIL(8, "订单推送失败"),
    AUTO_PASS_2_PUSHING(9, "自动审核通过到订单推送中"),
    CMS_PASS_2_PUSHING(10, "手动审核通过到订单推送中"),
    PUSS_FAIL_2_PUSHING(11, "订单推送失败到订单推送中"),
    PUSS_SUCCESS_2_WAIT_RECEIVING(12, "订单推送成功到待收货"),

    CUSTOMER_CANCEL(13, "用户取消"),
    //todo 立即支付？
    PAYED_FAIL_THEN_PAN_AGAIN(14, "支付失败，后再次支付"),
    RECEIVED(15, "物流签收或者超过15天自动签收或者用户手动确认收货"),
    PUSS_SUCCESS_2_PHARMACY(16, "订单推送成功到药房"),
    PHARMACY_SUCCESS_2_WAIT_RECEIVING(17, "药房接收成功到待收货"),
    PHARMACY_SUCCESS_2_SUPPLIER_CANCEL(18, "药房接收成功到三方订单取消"),
    FINISH_DIRECTLY(18,"直接完成"),
    ;


    private Integer code;

    private String name;

    @Override
    public Integer getCode() {
        return code;
    }

    @Override
    public String getName() {
        return name;
    }

    /**
     * 通过name获取枚举类型
     *
     * @param name
     * @return
     */
    public static OrderStatusChangeEnum getByName(String name) {
        if (StringUtils.isBlank(name)) {
            return null;
        }
        for (OrderStatusChangeEnum changeEnum : OrderStatusChangeEnum.values()) {
            if (Objects.equals(changeEnum.name, name)) {
                return changeEnum;
            }
        }
        return null;
    }


}
