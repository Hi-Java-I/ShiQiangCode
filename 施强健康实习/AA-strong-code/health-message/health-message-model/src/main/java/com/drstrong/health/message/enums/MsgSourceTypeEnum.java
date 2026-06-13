package com.drstrong.health.message.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * 消息来源
 *
 * @author zhangzhenwu@cnstrong.cn
 * @since 2024/12/26
 */
@Getter
public enum MsgSourceTypeEnum {

    DOCTOR_PATIENT_GROUP_MSG(0, "三方群消息"),
    PATIENT_PRIVATE_GROUP_MSG(2, "患者私聊群消息"),
    AI_KNOWLEDGE_MSG(9, "AI知识库消息"),
    ;

    private final Integer type;
    private final String description;

    MsgSourceTypeEnum(Integer type, String description) {
        this.type = type;
        this.description = description;
    }

    public static MsgSourceTypeEnum getMsgSourceTypeByType(Integer type) {
        return Arrays.stream(MsgSourceTypeEnum.values())
                .filter(msgKindEnum -> Objects.equals(msgKindEnum.getType(), type))
                .findFirst().orElse(null);
    }
}
