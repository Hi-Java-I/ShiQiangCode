package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author Zan
 * @Create 2024/11/15 14:55
 * @ClassName: QualityInspectionRuleEnum
 * @Description : 痕迹 / 触达 规则枚举
 */
@AllArgsConstructor
@Getter
public enum QualityInspectionRuleEnum {

    OTHER(0, "其他"),

    IM(1, "IM消息"),

    PHONE(2, "虚拟电话"),

    SMS(3, "短信"),

    MEDICINE_RECORD(4, "诊疗记录");

    private Integer code;

    private String description;
}
