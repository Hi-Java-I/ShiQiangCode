package com.drstrong.health.user.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author Zan
 * @Create 2025/9/28 15:16
 * @ClassName: ScaleCenterTypeEnum
 * @Description : 健康量表中心类型区分枚举
 */
@AllArgsConstructor
@Getter
public enum ScaleCenterTypeEnum {

    /**
     * 健康量表中心类型区分枚举
     */
    OLD_SURVEY(1, "老健康随访量表"),

    NEW_MIDDLE_PLATFORM_SURVEY(2, "新中台量表中心"),

    NEW_PROJECT_SURVEY(3, "项目量表"),

    ;

    private final Integer value;

    private final String description;

}
