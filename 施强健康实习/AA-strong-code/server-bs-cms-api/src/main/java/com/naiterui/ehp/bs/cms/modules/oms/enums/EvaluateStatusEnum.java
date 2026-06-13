package com.naiterui.ehp.bs.cms.modules.oms.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;

/**
 * @author zws
 * 问诊评价的评价状态
 */
@Getter
public enum EvaluateStatusEnum {
    /**
     * 待评价
     */
    WAIT_EVALUATE(0, "待评价"),
    /**
     * 已评价
     */
    HAVE_EVALUATE(1, "已评价"),
    ;
    private Integer code;
    private String des;

    EvaluateStatusEnum(Integer code, String des) {
        this.code = code;
        this.des = des;
    }

    public static String getDesByCode(Integer code) {
        EvaluateStatusEnum evaluateStatusEnum = Arrays.stream(EvaluateStatusEnum.values())
                .filter(x -> Objects.equals(x.getCode(), code)).findFirst().orElse(null);
        return Optional.ofNullable(evaluateStatusEnum)
                .map(EvaluateStatusEnum::getDes).orElse(null);
    }
}
