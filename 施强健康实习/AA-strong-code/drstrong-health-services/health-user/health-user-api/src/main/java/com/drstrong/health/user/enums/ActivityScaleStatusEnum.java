package com.drstrong.health.user.enums;

import lombok.Getter;

@Getter
public enum ActivityScaleStatusEnum {

    NOT_FILLED(0, "未填写"),
    FILLED(1, "已填写"),
    AI_FILLING(2, "填写中(AI)"),
    AI_FILLED(3, "已填写(AI)");

    private final Integer value;

    private final String description;

    ActivityScaleStatusEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }

    public static String getDescriptionByValue(Integer scaleStatus) {
        for (ActivityScaleStatusEnum statusEnum : ActivityScaleStatusEnum.values()) {
            if (statusEnum.getValue().equals(scaleStatus)) {
                return statusEnum.getDescription();
            }
        }
        return null;
    }

    /**
     * 判断是否已填写
     */
    public static boolean isFilled(Integer scaleStatus) {
        return scaleStatus != null && (scaleStatus.equals(FILLED.getValue()) || scaleStatus.equals(AI_FILLED.getValue()));
    }

}
