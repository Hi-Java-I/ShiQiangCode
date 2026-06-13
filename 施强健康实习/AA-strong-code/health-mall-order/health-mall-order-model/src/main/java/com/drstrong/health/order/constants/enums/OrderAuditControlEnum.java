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
public enum OrderAuditControlEnum implements BaseCode<Integer,String> {

    /**
     * 审核控制
     */
    AUDIT_PAUSE(1,"暂停审核"),
    AUDIT_RECOVER(2,"恢复审核"),
    ;


    private Integer code;

    private String name;

    public static String getAuditControlName(Integer value) {
        for (OrderAuditControlEnum orderAuditControlEnum : OrderAuditControlEnum.values()) {
            if (value.equals(orderAuditControlEnum.getCode())) {
                return orderAuditControlEnum.getName();
            }
        }
        return "";
    }
}
