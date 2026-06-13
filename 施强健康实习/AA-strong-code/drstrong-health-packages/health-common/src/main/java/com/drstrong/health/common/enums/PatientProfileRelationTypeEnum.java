package com.drstrong.health.common.enums;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;

@JsonFormat(shape = JsonFormat.Shape.OBJECT)
@Getter
public enum PatientProfileRelationTypeEnum {

    SELF(0, "本人"),
    FATHER(1, "父母"),
//    MOTHER(2, "母亲"),
    SPOUSE(3, "爱人"),
    CHILD(4, "子女"),
    RELATIVE(5, "亲戚朋友"),
    OTHER(6, "其他");

    private final Integer code;
    private final String desc;

    PatientProfileRelationTypeEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    /**
     * 根据编码获取枚举
     */
    public static PatientProfileRelationTypeEnum getByCode(Integer code) {
        if (code == null) return null;
        for (PatientProfileRelationTypeEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }

    /**
     * 根据编码获取描述
     */
    public static String getDescByCode(Integer code) {
        PatientProfileRelationTypeEnum relation = getByCode(code);
        return relation != null ? relation.getDesc() : "";
    }

    /**
     * 验证编码是否有效
     */
    public static boolean isValid(Integer code) {
        return getByCode(code) != null;
    }

}
