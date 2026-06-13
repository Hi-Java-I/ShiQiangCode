package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author Zan
 * @Create 2025/12/10 10:09
 * @ClassName: CureConsultStatusEnum
 * @Description : 公共问诊状态枚举
 */
@AllArgsConstructor
@Getter
public enum CureConsultStatusEnum {

    /**
     * 公共问诊状态枚举
     */
    TO_BE_CONSULTED(0,"待支付"),

    CONSULTING(1,"问诊中"),

    FINISHED(2,"已结束"),

    AUTO_CANCELED(3,"超时自动取消"),

    DOCTOR_CANCELED(4,"医生主动取消"),

    TO_ACCEPT(5,"待接诊"),

    ;

    private final Integer value;

    private final String desc;
}
