package com.drstrong.health.common.enums;

import com.alibaba.fastjson.annotation.JSONType;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * 扫码奖励状态
 *
 * @author zhangzhenwu@cnstrong.cn
 * @data 2024/11/18
 */
@Getter
@JSONType(serializeEnumAsJavaBean = true)
@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum DetermineReasonTypeEnum {
    UNRELATED(0, "未关联", "未补充诊疗记录"),
    ALREADY_ASSOCIATED_TO_BE_DETERMINED(1, "已关联待判定", "已补充诊疗记录，待判定"),
    RELATED_WITHIN_SAME_PERIOD(2, "同周期已有关联", "已补充诊疗记录，待判定"),
    COMPLETE_THREE_ELEMENTS(3, "三要素齐全", "系统判定"),
    RELATED_WITHIN_SAME_PERIOD_JUDGED(4, "同周期有已关联且已判定", "本全病程周期内已有扫码判定"),
    WRITE_PRESCRIPTION(5, "开方", "线上开方"),
    NO_NEED_FOR_FOLLOW_UP_VISITS(6, "无需复诊", "补充诊疗记录但无需复诊"),
    NEW_CYCLE_START_UNCONFIRMED_FOLLOW_UP_DATE(7, "新周期开始未确认复诊日期", "新周期开始未确认复诊日期"),
    ALREADY_ASSOCIATED_NOT_REWARDED(8, "已关联未奖励", "已补充诊疗记录但不为患者确认"),
    REWARD_FIRST_THEN_WRITE_PRESCRIPTION(9, "先奖励后开方", "先奖励后开方"),
    ;

    private final Integer value;
    private final String reason;
    private final String copywriting;

    DetermineReasonTypeEnum(Integer value, String reason, String copywriting) {
        this.value = value;
        this.reason = reason;
        this.copywriting = copywriting;
    }

    public static DetermineReasonTypeEnum getByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst().orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }
}
