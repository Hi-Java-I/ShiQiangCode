package com.drstrong.health.user.enums;

import lombok.Getter;

@Getter
public enum ActivityProjectStatusEnum {

    NOT_STARTED(0, "未开始"),
    IN_PROGRESS(1, "进行中"),
    ENDED(2, "已结束");

    private final Integer value;

    private final String description;

    ActivityProjectStatusEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }

    public static String getDescriptionByValue(Integer projectStatus) {
        for (ActivityProjectStatusEnum statusEnum : ActivityProjectStatusEnum.values()) {
            if (statusEnum.getValue().equals(projectStatus)) {
                return statusEnum.getDescription();
            }
        }
        return null;
    }
}
