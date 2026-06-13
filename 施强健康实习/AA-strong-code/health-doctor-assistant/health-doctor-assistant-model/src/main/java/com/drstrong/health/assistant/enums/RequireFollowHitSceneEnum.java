package com.drstrong.health.assistant.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

@Getter
public enum RequireFollowHitSceneEnum {
    INITIAL_STATUS_OR_DA_SUBMIT(0, "初始状态或健管提交"),
    PATIENT_UN_BINDING_DOCTOR(1, "患者未绑定医生"),
    PATIENT_BINDING_UN_CONSULT(2, "患者已绑定医生未发起问诊"),
    CONSULT_SET_CANCEL_CURE(3, "患者问诊后开具处方无复诊日期"),
    SUPPLEMENT_SET_CANCEL_CURE(4, "补充诊疗记录无复诊日期"),
    CONSULT_UN_RECOMMEND(5, "患者问诊后未开具处方"),
    PATIENT_UN_BINDING_SEND_MSG(6, "患者未绑定医生导诊群回复消息"),
    //单开健康辅助方无复诊日
    SINGLE_HEALTH_RECOMMEND_SET_UN_CURE(7, "开具健康辅助方"),
    ;

    private final Integer value;
    private final String description;

    RequireFollowHitSceneEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }

    public static String getDescriptionByValue(Integer value) {
        return Arrays.stream(RequireFollowHitSceneEnum.values()).filter(x -> Objects.equals(value, x.getValue())).findFirst()
                .map(RequireFollowHitSceneEnum::getDescription).orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }
}
