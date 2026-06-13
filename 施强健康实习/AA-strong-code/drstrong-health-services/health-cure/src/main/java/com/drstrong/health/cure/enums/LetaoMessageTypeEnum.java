package com.drstrong.health.cure.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * @author aliangstory
 */

@Getter
@AllArgsConstructor
@NoArgsConstructor
public enum LetaoMessageTypeEnum {

    COMMON_MESSAGE("common","通用消息"),

    REPORT_FORMS("reportForms","报表"),

    NOT_EFFECT_SCAN("notEffectScan","未生效扫码"),

    DOCTOR_TEAM("doctorTeam"," 团队"),

    GROUP_IM_NOTICE("group-im-notice","群发");

    private String value;
    private String desc;
}
