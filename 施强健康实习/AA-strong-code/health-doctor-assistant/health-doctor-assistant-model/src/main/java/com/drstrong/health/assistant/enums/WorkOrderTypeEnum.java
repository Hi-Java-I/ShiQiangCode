package com.drstrong.health.assistant.enums;

import lombok.Getter;

/**
 * 工单类型
 */
@Getter
public enum WorkOrderTypeEnum {

    DOCTOR_ASSISTANT(1,"医生医助"),
    TEST_DOCTOR_ASSISTANT(2,"测试医生医助"),
    BD_ASSISTANT(3,"销售医助");

    /**
     * 工单类型
     */
    private Integer workOrderType;
    /**
     * 描述
     */
    private String desc;
    WorkOrderTypeEnum(Integer workOrderType,String desc){
        this.workOrderType=workOrderType;
        this.desc=desc;
    }

}
