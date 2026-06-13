package com.drstrong.health.order.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @ClassName: DeliveryTypeEnum
 * @Author:fant
 * @Description: 上下架枚举类
 * @Date:Create in 13:55 2021/12/6
 * @version: v1.0
 */
@Getter
@AllArgsConstructor
public enum UpOffStatusEnum implements BaseCode<Integer,String> {

    /**
     * 微信支付
     */
    UP_STATUS(1,"已上架"),
    OFF_STATUS(0,"未上架"),
    ;
    private Integer code;

    private String name;

}
