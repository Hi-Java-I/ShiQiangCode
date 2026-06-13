package com.drstrong.health.common.enums;

import lombok.Getter;

@Getter
public enum MeetingRoomBizTypeEnum {

    VIDEO_CONSULT(1, "视频咨询"),
    ;

    private final Integer type;
    private final String description;

    MeetingRoomBizTypeEnum(Integer type, String description) {
        this.type = type;
        this.description = description;
    }
}
