package com.drstrong.health.common.enums;

import lombok.Getter;


@Getter
public enum LeTaoMsgBizCodeEnum {

    REPORT_FORMS("reportForms", "报表");

    private String bizCode;
    private String description;


    LeTaoMsgBizCodeEnum(String bizCode, String description) {
        this.bizCode = bizCode;
        this.description = description;
    }

}
