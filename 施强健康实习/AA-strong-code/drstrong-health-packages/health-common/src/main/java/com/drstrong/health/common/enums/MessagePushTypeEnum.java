package com.drstrong.health.common.enums;

import com.drstrong.health.common.exception.BusinessException;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 消息推送type枚举
 *
 * @author liuqiuyi
 * @date 2025/7/11 11:13
 */
@Getter
@AllArgsConstructor
public enum MessagePushTypeEnum {
    /**
     *
     */
    ACCOUNT_ACTIVITY(1, "账户动态", "账户动态"),
    DIAGNOSIS_FOLLOW_UP(2, "诊后随访结果", "诊后随访结果"),
    XSKT_LIVE_CLASS_TEACHER(3, "直播课上课通知", "心身课堂-直播课教师上课通知（教师）"),
    XSKT_LIVE_CLASS_STUDENT(4, "直播课上课通知", "心身课堂-直播课学生上课通知（学生）"),
    XSKT_LIVE_CLASS_REGIST_SUCCESS(5, "直播课报名成功通知", "心身课堂-直播课报名成功通知"),
    XSKT_CHOOSE_CLASS_REGIST_SUCCESS(6, "点播课报名成功通知", "心身课堂-点播课报名成功通知"),
    XSKT_CHOOSE_CLASS_CLASS_REMINDERS(7, "点播课上课提醒", "心身课堂-点播课上课提醒"),
    ;

    private final Integer code;
    private final String title;
    private final String desc;

    public static MessagePushTypeEnum getMessagePushTypeEnumByCode(Integer code) {
        for (MessagePushTypeEnum value : MessagePushTypeEnum.values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        throw new BusinessException("根据code未找到消息类型枚举");
    }
}
