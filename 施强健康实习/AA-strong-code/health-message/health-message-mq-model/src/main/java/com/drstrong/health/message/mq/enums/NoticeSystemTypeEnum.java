package com.drstrong.health.message.mq.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * @author zws
 * 系统通知类型
 */

@Getter
public enum NoticeSystemTypeEnum {

    /**
     * 账户动态
     */
    ACCOUNT_INFORMATION(1, "SOURCE_DOCTOR_DYNAMIC_ACCOUNT_INFORMATION"),
    /**
     * 诊后随访结果
     */
    FOLLOW_UP(2, "SOURCE_DOCTOR_DYNAMIC_FOLLOW_UP"),
    ;
    private final Integer code;
    private final String des;

    NoticeSystemTypeEnum(Integer code, String des) {
        this.code = code;
        this.des = des;
    }

    public static NoticeSystemTypeEnum getNoticeSystemTypeEnumByType(Integer code) {
        return Arrays.stream(NoticeSystemTypeEnum.values())
                .filter(noticeSystemTypeEnum -> Objects.equals(noticeSystemTypeEnum.getCode(), code))
                .findFirst().orElse(null);
    }

    public static NoticeSystemTypeEnum getNoticeSystemTypeEnumByDes(String des) {
        return Arrays.stream(NoticeSystemTypeEnum.values())
                .filter(noticeSystemTypeEnum -> Objects.equals(noticeSystemTypeEnum.getDes(), des))
                .findFirst().orElse(null);
    }
}
