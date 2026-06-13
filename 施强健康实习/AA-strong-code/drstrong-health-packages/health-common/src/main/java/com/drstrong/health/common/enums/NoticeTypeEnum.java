package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Arrays;
import java.util.Objects;

/**
 * @author huangpeng
 * @description NoticeTypeEnum
 * @since 2025/3/13
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
public enum NoticeTypeEnum {

    PROJECT_JOIN(1, "项目加入通知", "项目加入通知", "医生您好，您已加入《%s》项目，点击查看项目详情。");

    private Integer type;

    private String name;

    private String title;

    private String noticeMsg;

    public static NoticeTypeEnum getNameByType(Integer type) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getType(), type)).findFirst().get();
    }
}
