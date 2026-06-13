package com.naiterui.ehp.bs.doctor.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zws
 * 量表推送状态
 */
@Getter
public enum SurveySendStateEnum {
    /**
     * 已发送
     */
    SEND(-1, "已发送"),

    ANSWER_AFTER(-2, "患者已经填写"),

    ANSWER_BEFORE(-3, "患者未填写"),

    /**
     * 待推送
     */
    NOT_PUSH(0, "待推送"),
    /**
     * 已推送
     */
    PUSH(1, "已推送"),
    /**
     * 已填写
     */
    ANSWERED(2, "已填写"),
    /**
     * 已指导
     */
    GUIDED(3, "已指导"),
    /**
     * 已完成，导诊量表患者填写时
     */
    FINISH(4, "已完成"),
    ;
    private final Integer code;
    private final String des;

    SurveySendStateEnum(Integer code, String des) {
        this.code = code;
        this.des = des;
    }

    private static List<Integer> getSend() {
        return Arrays.asList(PUSH.code, ANSWERED.code, GUIDED.code, FINISH.code);
    }

    private static List<Integer> getAnswerAfter() {
        return Arrays.asList(ANSWERED.code, GUIDED.code, FINISH.code);
    }

    private static List<Integer> getAnswerBefore() {
        return Arrays.asList(NOT_PUSH.code, PUSH.code);
    }

    public static List<Integer> getSurveySendStateList(Integer code) {
        if (SEND.code.equals(code)) {
            return getSend();
        } else if (ANSWER_AFTER.code.equals(code)) {
            return getAnswerAfter();
        } else if (ANSWER_BEFORE.code.equals(code)) {
            return getAnswerBefore();
        }
        return Arrays.stream(SurveySendStateEnum.values())
                .map(SurveySendStateEnum::getCode)
                .filter(surveySendStateEnumCode -> surveySendStateEnumCode.equals(code)).collect(Collectors.toList());
    }

}
