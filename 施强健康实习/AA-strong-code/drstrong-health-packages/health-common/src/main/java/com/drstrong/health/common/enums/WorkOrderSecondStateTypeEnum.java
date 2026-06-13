package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author zzw
 * @Date 2022/9/27
 * 工单状态
 **/
@Getter
@AllArgsConstructor
public enum WorkOrderSecondStateTypeEnum {

    RESOLVED(1, "已解决"),
    UNRESOLVED(2, "未解决"),
    NO_SOLVE(3, "无需解决"),
    CONDITION_INVALID(4, "条件时效"),
    OVERTIME_INVALID(5, "超时失效"),
    EXPIRE(6, "已过期");

    private Integer code;
    private String name;
}
