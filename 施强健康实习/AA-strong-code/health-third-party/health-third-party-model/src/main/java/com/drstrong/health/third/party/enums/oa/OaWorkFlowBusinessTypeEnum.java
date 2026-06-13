package com.drstrong.health.third.party.enums.oa;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.Accessors;

/**
 * @author liuqiuyi
 * @date 2025/10/20 14:41
 */
@AllArgsConstructor
@Getter
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("OA 审批流的枚举类型")
public enum OaWorkFlowBusinessTypeEnum {
    /**
     *
     */
    CHANGE_BIND(1, "BD换绑",""),
    CHANGE_APPROVAL(2, "数据导航-客户周期变更", "clientAdvanceApprove"),
    ;

    private final Integer code;

    private final String desc;

    private final String workflowCode;

    public static OaWorkFlowBusinessTypeEnum getByCode(Integer code) {
        for (OaWorkFlowBusinessTypeEnum value : OaWorkFlowBusinessTypeEnum.values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("code: " + code + " not exists");
    }
}
