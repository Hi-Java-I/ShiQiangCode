package com.drstrong.health.assistant.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * 优秀案例状态值枚举
 */
@Getter
public enum ExcellentAuditStatusEnum {

    /**
     * 审核状态 0-待审核 1-审核中 2-审核通过 3-审核不通过
     */
    WAIT_AUDIT(0, "待审核"),
    AUDITING(1, "审核中"),
    AUDIT_PASS(2, "审核通过"),
    AUDIT_FAIL(3, "审核不通过");



    private final Integer code;
    private final String value;

    ExcellentAuditStatusEnum(Integer code, String value) {
        this.code = code;
        this.value = value;
    }

    public static String getExcellentAuditStatusValueByCode(Integer code) {
        return Arrays.stream(ExcellentAuditStatusEnum.values()).filter(x -> Objects.equals(code, x.getCode())).findFirst()
                .map(ExcellentAuditStatusEnum::getValue).orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }
}
