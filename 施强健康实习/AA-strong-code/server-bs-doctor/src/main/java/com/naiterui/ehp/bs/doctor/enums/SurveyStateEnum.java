package com.naiterui.ehp.bs.doctor.enums;

import cn.hutool.core.collection.CollUtil;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author zws
 */

@Getter
public enum SurveyStateEnum {
    NOT_SEND(0, "未发送"),
    NOT_FILLED(1, "未填写"),
    FILLED(2, "已填写"),
    GUIDANCE(3, "已指导"),
    FINISH(4, "已完成"),
    ;
    private Integer code;
    private String des;
    private static String msg = "量表未知";

    private SurveyStateEnum(Integer code, String des) {
        this.code = code;
        this.des = des;
    }

    public static String getDes(Integer code) {
        List<SurveyStateEnum> surveyStateEnumList = Arrays.stream(SurveyStateEnum.class.getEnumConstants())
                .filter(surveyStateEnum -> Objects.equals(surveyStateEnum.getCode(), code)).collect(Collectors.toList());
        return CollUtil.isNotEmpty(surveyStateEnumList) ? surveyStateEnumList.get(0).getDes() : msg;
    }
}
