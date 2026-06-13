package com.naiterui.ehp.bs.cms.modules.oms.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;

/**
 * @author zws
 * 精选状态枚举
 */
@Getter
public enum EvaluateChosenStatusEnum {
    /**
     * 未精选
     */
    NO_CHOSEN(0, "未精选"),
    /**
     * 已精选
     */
    HAVE_CHOSEN(1, "已精选"),
    ;
    private Integer code;
    private String des;

    EvaluateChosenStatusEnum(Integer code, String des) {
        this.code = code;
        this.des = des;
    }

    public static String getDesByCode(Integer code) {
        EvaluateAuditStatusEnum evaluateStatusEnum = Arrays.stream(EvaluateAuditStatusEnum.values())
                .filter(x -> Objects.equals(x.getCode(), code)).findFirst().orElse(null);
        return Optional.ofNullable(evaluateStatusEnum)
                .map(EvaluateAuditStatusEnum::getDes).orElse(null);
    }
}
