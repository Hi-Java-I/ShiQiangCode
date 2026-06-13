package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author zzw
 * @Date 2022/9/27
 * 工单子状态
 **/
@Getter
@AllArgsConstructor
public enum WorkOrderStateTypeEnum {

    INIT(0, "初始化"),
    TO_BE_ALLOCATE(1, "待分配"),
    PENDING(100, "待处理"),
    DOING(101, "处理中"),
    FINISHED(200, "已完成");

    private Integer code;
    private String name;
}
