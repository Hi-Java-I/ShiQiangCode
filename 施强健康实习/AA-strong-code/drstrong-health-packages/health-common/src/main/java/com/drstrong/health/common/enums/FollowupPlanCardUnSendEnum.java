package com.drstrong.health.common.enums;

import cn.hutool.core.text.CharSequenceUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.Objects;


@AllArgsConstructor
@NoArgsConstructor
@Getter
public enum FollowupPlanCardUnSendEnum {

    THIRD_TIME_CHAT_RECORD(0, "推送时前三小时三方群或患者私聊群有聊天记录"),
    PATIENT_CHAT_RECORD(1, "前三天三方或私聊患者没说过话"),
    MEDICATION_SCHEDULE_EFFECTIVE(2, "用药计划失效"),
    OTHER(3,"其他"),
    LAST_ONE_DON_NOT_SEND(4,"最后一次不发放"),
    EXIST_ORDER_POSTSALE(5,"已发起售后"),
    VALID_JUDGMENT(6,"判定有效"),
    MIND_BODY_FORM_EXISTS(7,"周期内存在心身临观表单"),
    HOSPITAL_FOLLOWUP_PLAN_EXISTS(8,"周期内存在随访任务"),
    ;

    private Integer value;

    private String name;
    public static String getDescriptionByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst()
                .map(FollowupPlanCardUnSendEnum::getName).orElse(CharSequenceUtil.EMPTY);
    }
}
