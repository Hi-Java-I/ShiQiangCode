package com.drstrong.health.user.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 合同协议模板类型枚举
 * @author gujiadi@cnstrong.cn
 * @date 2022/9/15
 */
@Getter
@AllArgsConstructor
public enum TemplateTypeEnum {

    UNKNOWN(0, "未知"),
    AGREEMENT(1, "协议"),
    CONTRACT(2, "合同");

    private Integer code;
    private String name;

}
