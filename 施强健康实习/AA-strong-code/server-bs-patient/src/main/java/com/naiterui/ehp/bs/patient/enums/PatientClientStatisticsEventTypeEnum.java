package com.naiterui.ehp.bs.patient.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 *  患者统计事件类型
 *  100收到离线模板消息，1001点击模板消息，1002点击IM消息，1003发送IM消息 ，
 *  200收到处方模板消息，2001点击查看处方详情，2002点击购买，2003点击结算，2004点击支付
 *
 * @author lx
 * @date 2022/11/5 16:09
 */
@Getter
@AllArgsConstructor
public enum PatientClientStatisticsEventTypeEnum {
    RECEIVE_OFFLINE_MSG("100","收到离线模板消息"),
    CLICK_OFFLINE_MSG("1001","点击离线模板消息"),
    CLICK_IM_MSG("1002","点击IM消息"),
    CLICK_SEND_MSG("1003","发送IM消息"),
    RECEIVE_RECOM_OFFLINE_MSG("200","收到处方模板消息"),
    CLICK_RECOM_DETAIL("2001","点击查看处方详情"),
    CLICK_BUY_RECOM("2002","点击购买"),
    CLICK_SETTLEMENT("2003","点击结算"),
    CLICK_PAY("2004","点击支付");

    private final String code;
    private final String desc;

    public static PatientClientStatisticsEventTypeEnum getByCode(String code){
        return Arrays.stream(values()).filter(v -> Objects.equals(v.getCode(), code)).findFirst().orElse(null);
    }
}
