package com.drstrong.health.assistant.enums;

import cn.hutool.core.text.CharSequenceUtil;
import lombok.Getter;

import java.util.Objects;

/**
 * @author huangpeng
 * @description SubWorkOrderEventTypeEnum
 * @since 2024/11/14
 */
@Getter
public enum SubWorkOrderEventTypeEnum {

    SUB_WORK_ORDER_GENERATE("subWorkOrderGenerate", "子待办生成"),
    SUB_WORK_ORDER_HANDLE("subWorkOrderHandle", "子待办处理"),
    SUB_WORK_ORDER_AUTO_COMPLETE_EVENT("subWorkOrderAutoCompleteEvent", "子待办自动完成"),
    SUB_WORK_ORDER_INVALID_EVENT("subWorkOrderInvalidEvent", "子待办失效"),
    SUB_WORK_ORDER_COMPLETE_EVENT("subWorkOrderCompleteEvent", "子待办手动完成"),
    SUB_WORK_ORDER_ROLL_BACK("subWorkOrderRollbackEvent", "子待办回滚"),
    SUB_WORK_ORDER_TRANSFER("subWorkOrderTransferEvent", "子待办转交");

    private String value;

    private String code;

    SubWorkOrderEventTypeEnum(String code, String value) {
        this.code = code;
        this.value = value;
    }

    public static String getByCode(String code) {
        if (Objects.isNull(code)) {
            return null;
        }
        for (SubWorkOrderEventTypeEnum value : SubWorkOrderEventTypeEnum.values()) {
            if (Objects.equals(value.getCode(), code)) {
                return value.getValue();
            }
        }
        return CharSequenceUtil.EMPTY;
    }
}
