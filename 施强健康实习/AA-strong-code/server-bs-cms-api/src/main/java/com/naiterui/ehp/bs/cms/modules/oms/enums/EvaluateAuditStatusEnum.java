package com.naiterui.ehp.bs.cms.modules.oms.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;

/**
 * @author zws
 * 问诊评价的审核状态
 */
@Getter
public enum EvaluateAuditStatusEnum {
    /**
     * 待审核
     */
    WAIT_AUDIT(0, "待审核"),
    /**
     * 审核通过
     */
    HAVE_PASS(1, "审核通过"),
    /**
     * 审核不通过
     */
    HAVE_NO_PASS(2, "审核不通过"),
    ;
    private Integer code;
    private String des;

    EvaluateAuditStatusEnum(Integer code, String des) {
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
