package com.drstrong.health.third.party.tccc.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TcccActionEnums {
    CDR("cdr", "通话记录"),
    RECORD("record", "录音数据");
    private final String code;
    private final String desc;
}
