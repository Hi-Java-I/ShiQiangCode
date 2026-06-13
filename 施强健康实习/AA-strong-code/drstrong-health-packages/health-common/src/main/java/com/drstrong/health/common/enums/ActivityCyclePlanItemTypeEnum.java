package com.drstrong.health.common.enums;

import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * @author zws
 */
@Getter
public enum ActivityCyclePlanItemTypeEnum {

    /**
     * 药品签收
     */
    DRUG_RECEIPT(1, "药品签收"),

    /**
     * 用药结束
     */
    END_MEDICAL(2, "用药结束"),

    /**
     * 上传线下病历
     */
    UPLOAD_OFFLINE_MEDICAL_RECORDS(3, "上传线下病历"),

    /**
     * 购买完成时间
     */
    PURCHASE_FINISH(4, "购买完成");

    private final Integer code;
    private final String des;

    ActivityCyclePlanItemTypeEnum(Integer code, String des) {
        this.code = code;
        this.des = des;
    }

    public static ActivityCyclePlanItemTypeEnum getByCode(Integer code) {
        return Arrays.stream(ActivityCyclePlanItemTypeEnum.values()).filter(x -> Objects.equals(code, x.getCode()))
                .findFirst().orElse(null);
    }
}
