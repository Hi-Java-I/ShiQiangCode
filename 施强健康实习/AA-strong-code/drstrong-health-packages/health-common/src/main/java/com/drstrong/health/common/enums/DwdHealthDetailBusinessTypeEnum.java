package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum DwdHealthDetailBusinessTypeEnum {

    QUESTIONNAIRE(4L, "问卷"),
    VOICE(6L, "语音"),
    FOLLOW_UP_WORK_OREDER(31L, "随访跟进工单");

    private Long code;
    private String name;
}
