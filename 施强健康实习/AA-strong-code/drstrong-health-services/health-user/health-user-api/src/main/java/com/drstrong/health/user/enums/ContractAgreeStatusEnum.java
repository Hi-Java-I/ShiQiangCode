package com.drstrong.health.user.enums;

import lombok.Getter;

@Getter
public enum ContractAgreeStatusEnum {

    PASSWORD(1, "密码签署"),
    UN_PASSWORD(2, "免密签署"),
    FACE_RECOGNITION(3, "人脸识别");

    private Integer code;
    private String value;

    ContractAgreeStatusEnum(Integer code, String value) {
        this.code = code;
        this.value = value;
    }
}
