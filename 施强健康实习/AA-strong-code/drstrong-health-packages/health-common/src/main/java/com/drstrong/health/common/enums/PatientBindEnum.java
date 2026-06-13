package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author Zan
 * @Create 2025/4/27 11:08
 * @ClassName: PatientBindEnum
 * @Description : 患者绑定状态枚举
 */
@AllArgsConstructor
@Getter
public enum PatientBindEnum {

    /**
     * 1-未注册，2-未绑定医生，3-已绑定医生, 4-已绑定医生，未绑定当前医生
     * 患者绑定状态枚举
     */
    UNREGISTERED(1, "未注册"),
    UNBOUND_DOCTOR(2, "未绑定医生"),
    DOCTOR_BOUND(3, "已绑定医生"),
    DOCTOR_BOUND_BUT_NOT_THIS_DOCTOR(4, "已绑定医生，未绑定当前医生"),
    ;

    private final Integer value;
    private final String description;
}
