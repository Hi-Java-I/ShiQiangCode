package com.drstrong.health.common.enums;

import com.alibaba.fastjson.annotation.JSONType;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;

@Getter
@JSONType(serializeEnumAsJavaBean = true)
@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum DoctorSurveyEnum {

    DEFAULT_TYPE_ALL(0,"全局"),
    DEFAULT_TYPE_MALE(1,"男性"),
    DEFAULT_TYPE_FEMALE(2,"女性"),
    DEFAULT_TYPE_CHILD(3,"儿童"),
    DEFAULT_TYPE_OLD(4,"老人"),
    ;
    @ApiModelProperty("随访量表-是否为默认值:是")
    public static final int DEFAULT_VALUE_YES = 1;
    @ApiModelProperty("随访量表-是否为默认值:否 ")
    public static final int  DEFAULT_VALUE_NO = 0;
    @ApiModelProperty("每次问诊都发送")
    public static final int  DEFAULT_VALUE_ALL_SEND = 1;
    @ApiModelProperty("仅首次问诊发送")
    public static final int  DEFAULT_VALUE_ONLY_FIRST = 0;

    private final Integer value;
    private final String description;

    DoctorSurveyEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }
}
