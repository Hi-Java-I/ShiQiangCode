package com.drstrong.health.message.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * 消息分类
 *
 * @author gujiadi@cnstrong.cn
 * @since 2023/2/2
 */
@Getter
public enum MsgKindEnum {

    SYSTEM(1, "系统消息"),
    BANNER(2, "banner图"),
    ;

    private final Integer code;
    private final String description;

    MsgKindEnum(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public static MsgKindEnum getMsgKindEnumByType(Integer code) {
        return Arrays.stream(MsgKindEnum.values())
                .filter(msgKindEnum -> Objects.equals(msgKindEnum.getCode(), code))
                .findFirst().orElse(null);
    }
}
