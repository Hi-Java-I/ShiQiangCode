package com.drstrong.health.common.enums.cure;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * cure_consult_order 表 order_type 字段枚举
 *
 * @author liuqiuyi
 * @date 2025/11/3 19:18
 */
@AllArgsConstructor
@Getter
public enum ConsultOrderTypeEnum {
    /**
     * 订单类型：0普通订单 5诊疗服务费订单
     */
    NORMAL_ORDER(0, "普通订单"),
    TREATMENT_SERVICE_ORDER(5, "诊疗服务费订单"),
    ;

    private final Integer code;
    private final String desc;

    public static String getDescByCode(Integer code) {
        for (ConsultOrderTypeEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value.getDesc();
            }
        }
        return null;
    }
}
