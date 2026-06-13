package com.drstrong.health.user.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * 场景类型枚举
 * @author gujiadi@cnstrong.cn
 * @date 2022/9/15
 */
@Getter
@AllArgsConstructor
public enum SceneTypeEnum {

    UNKNOWN(0, "未知"),
    LICENSE_COOPERATION(1, "委托授权协议"),
    RELATIVITY_CARD_AUTHORIZATION(2, "亲属卡协议");

    private Integer code;
    private String name;

    public static String getNameByCode(Integer code) {
        return Arrays.stream(SceneTypeEnum.values()).filter(x -> Objects.equals(code, x.getCode())).findFirst()
                .map(SceneTypeEnum::getName).orElse("");
    }

}
