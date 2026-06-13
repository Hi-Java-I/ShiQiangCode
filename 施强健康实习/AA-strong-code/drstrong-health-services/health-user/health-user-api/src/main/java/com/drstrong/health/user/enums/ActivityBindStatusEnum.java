package com.drstrong.health.user.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author: zsy
 * @Date: 2025/5/14 14:03
 */
@AllArgsConstructor
@Getter
public enum ActivityBindStatusEnum {


    PENDING_BINDING(0, "待绑定"),
    BINDING_IN_PROGRESS(1, "绑定中"),
    BINDING_SUCCESSFUL(2, "绑定成功"),
    NOT_CONSULTED(3, "未接诊"),
    ;

    private final Integer value;
    private final String description;

}
