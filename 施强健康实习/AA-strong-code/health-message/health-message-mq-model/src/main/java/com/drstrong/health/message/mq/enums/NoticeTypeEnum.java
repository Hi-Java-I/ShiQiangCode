package com.drstrong.health.message.mq.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * @author zws
 * 通知类型
 * source与mongo中的notice_push表中的source对应
 */
@Getter
public enum NoticeTypeEnum {
    /**
     * 行业新闻
     */
    NOTICETYPE_NEW(1, "行业新闻"),
    /**
     * 医生学院
     */
    NOTICETYPE_DOCTOR(2, "医生学院"),
    /**
     * 系统公告
     */
    NOTICETYPE_SYSTEM(3, "SOURCE_DOCTOR_SYSTEM"),
    /**
     * 系统通知
     */
    NOTICETYPE_DYNAMIC(4, "SOURCE_DOCTOR_DYNAMIC"),
    /**
     * 随访结果通知
     */
    FOLLOWUP_CALLBACK(5, "SOURCE_DOCTOR_FOLLOWUP_CALLBACK"),
    /**
     * 运营活动通知
     */
    OPERATE_ACTIVITY(6, "SOURCE_DOCTOR_OPERATE_ACTIVITY"),

    /**
     * 明日预约复诊
     */
    DR_RESERVE_STATISTICS(7, "SOURCE_DOCTOR_RESERVE_STATISTICS"),

    /**
     * 医生学术讲座
     */
    ACADEMIC_LECTURE(8, "SOURCE_DOCTOR_ACADEMIC_LECTURE"),

    /**
     * 系统通知
     */
    NOTICETYPE_SYSTEM_NOTICE(9, "系统"),
    ;
    private final Integer code;
    private final String source;

    NoticeTypeEnum(Integer code, String source) {
        this.code = code;
        this.source = source;
    }

    public static NoticeTypeEnum getNoticeTypeEnumByType(Integer code) {
        return Arrays.stream(NoticeTypeEnum.values())
                .filter(noticeTypeEnum -> Objects.equals(noticeTypeEnum.getCode(), code))
                .findFirst().orElse(null);
    }

    /**
     * 是否是常驻通知
     */
    public static boolean IsPermanentNotice(Integer type) {
        NoticeTypeEnum[] permanentNotice = {NOTICETYPE_DYNAMIC, OPERATE_ACTIVITY};
        return Arrays.stream(permanentNotice).map(NoticeTypeEnum::getCode)
                .anyMatch(code -> Objects.equals(code, type));
    }
}
