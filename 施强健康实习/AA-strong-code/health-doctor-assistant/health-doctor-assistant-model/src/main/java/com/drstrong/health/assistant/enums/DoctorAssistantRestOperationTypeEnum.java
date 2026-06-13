package com.drstrong.health.assistant.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 医助休息操作类型枚举
 *
 * @Author ：leonis wu
 * @Date ： Created in 10:16 2024/9/2
 * @Description：医助休息操作类型枚举
 * @Modified By：
 */
@Getter
@AllArgsConstructor
public enum DoctorAssistantRestOperationTypeEnum {

    /**
     * 医助休息操作类型枚举
     */
    REST(1, "休息"),
    REST_OPEN(2, "开启自动休息"),
    REST_CLOSE(3, "关闭自动休息"),
    ;

    private Integer type;
    private String desc;

    public static DoctorAssistantRestOperationTypeEnum getByType(Integer type) {
        return Arrays.stream(DoctorAssistantRestOperationTypeEnum.values())
                .filter(item -> item.getType().equals(type))
                .findFirst().orElse(null);

    }
}
