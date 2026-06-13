package com.naiterui.ehp.bs.doctor.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Arrays;

/**
 * @Author: zsy
 * @Date: 2025/5/9 10:20
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
public enum MessageTitleEnum {

    ONE("认证审核未通过", "您的医师多点执业申请没有通过"),
    TWO("认证身份证有效期即将到期", "您的认证身份证有效期剩余"),
    THREE("认证审核已通过", "您的修改申请已审核通过"),
    FOUR("认证审核未通过", "您的修改申请审核没有通过"),
    FOURTEEN("认证审核未通过", "您的认证申请没有通过"),
    FIVE("认证审核已通过", "恭喜您的互联网医院认证已通过"),
    SIX("明日复诊预约患者提醒", "位患者线下就诊"),
    SEVEN("复诊情况随访问卷", "患者完成了「复诊情况随访问卷」"),
    EIGHT("用药情况随访问卷", "患者完成了「用药情况随访问卷」"),
    NINE("收益已入帐", "收益已入账"),
    TEN("推荐方审核", "恭喜您的推荐方"),
    ELEVEN("协定方上架提醒", "请前往问诊-开具处方-协定方进行使用"),
    TWELVE("量表完成提醒", "患者完成了「"),
    THIRTEEN("认证审核已通过", "恭喜您的互联网医院备案已通过"),
    ;

    /**
     * 消息标题
     */
    private String title;

    private String messageContent;

    public static String getTitleByMessage(String message) {
        return Arrays.stream(values())
                .filter(x -> message.contains(x.getMessageContent()))
                .map(MessageTitleEnum::getTitle)
                .findFirst().orElse("");
    }

}
