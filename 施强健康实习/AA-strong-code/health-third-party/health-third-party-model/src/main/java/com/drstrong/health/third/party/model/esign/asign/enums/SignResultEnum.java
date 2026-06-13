package com.drstrong.health.third.party.model.esign.asign.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 合同协议模板类型枚举
 * @author gujiadi@cnstrong.cn
 * @date 2022/9/15
 */
@Getter
@AllArgsConstructor
public enum SignResultEnum {

    WAITING_TO_SIGN(0, "等待签约"),
    SIGNING(1, "签约中"),
    SIGNED(2, "已签约"),
    EXPIRED(3, "过期"),
    VISA_REFUSAL(4, "拒签"),
    DELETE(-1, "删除"),
    ABNORMAL_STATUS(-2, "状态异常");

    private Integer code;
    private String name;

}
