package com.drstrong.ai.assistant.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * @Author: zsy
 * @Date: 2025/10/15 17:44
 */
@Getter
@AllArgsConstructor
public enum SceneStateEnum {

    /**
     * 场景状态枚举
     */
    REGISTER(0, "注册"),
    ENABLE(1, "启用"),
    IN_PROGRESS(2, "进行中"),
    END(3, "结束"),
    ;

    private Integer state;
    private String name;

    public static boolean whetherInitState(Integer state) {
        return REGISTER.getState().equals(state) || ENABLE.getState().equals(state);
    }

}
