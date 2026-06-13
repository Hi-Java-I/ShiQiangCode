package com.drstrong.health.third.party.enums.oa;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.Accessors;

/**
 * @author liuqiuyi
 * @date 2025/10/20 14:52
 */
@AllArgsConstructor
@Getter
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("OA 审批流的结果")
public enum OaWorkFlowApproveStatusEnum {
    /**
     * 通过,退回,拒绝,作废,归档 参照 OA 的枚举值
     */
    PASS(1, "通过"),
    RETURN(3, "退回"),
    REFUSE(2, "拒绝"),
    CANCEL(4, "作废"),
    ARCHIVE(5, "归档"),
    ;

    private final Integer code;
    private final String name;

    public static OaWorkFlowApproveStatusEnum getByCode(Integer code) {
        for (OaWorkFlowApproveStatusEnum value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("code: " + code + " not exists");
    }
}
