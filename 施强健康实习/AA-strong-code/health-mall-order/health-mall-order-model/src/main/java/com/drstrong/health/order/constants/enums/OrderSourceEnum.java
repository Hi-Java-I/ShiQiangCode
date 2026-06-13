package com.drstrong.health.order.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @ClassName: DeliveryTypeEnum
 * @Author:fant
 * @Description: 配送方式枚举类
 * @Date:Create in 13:55 2021/12/6
 * @version: v1.0
 */
@Getter
@AllArgsConstructor
public enum OrderSourceEnum implements BaseCode<Integer,String> {
    /**
     * 订单来自于公众号
     */
    TENCENT(0,"公众号"),
    APPLET(1,"小程序"),
    APP(2,"app"),
    ALI(3,"支付宝自费"),
    ;
    private Integer code;

    private String name;

}
