package com.drstrong.health.order.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.Objects;

/**
 * @ClassName: DeliveryTypeEnum
 * @Author:fant
 * @Description: 配送方式枚举类
 * @Date:Create in 13:55 2021/12/6
 * @version: v1.0
 */
@Getter
@AllArgsConstructor
public enum PayTypeEnum implements BaseCode<Integer, String> {

    /**
     * 微信支付
     */
    PAY_WE_CHAT(1, "微信支付", 0),

    PAY_BAND(2, "微信支付", 0),

    PAY_ZFB_AL(3, "支付宝自费支付", 1),

    PAY_ZFB_AL_YB(4, "支付宝医保支付", 1),
    ;


    private Integer code;

    private String name;

    private Integer consultPayType;


    public static Integer getConsultPayTypeByCode(Integer code) {
        return getPayTypeByPayChannel(code).consultPayType;
    }

    public static PayTypeEnum getPayTypeByPayChannel(Integer payChannel) {
        if (Objects.isNull(payChannel)) {
            return PAY_WE_CHAT;
        }
        for (PayTypeEnum value : PayTypeEnum.values()) {
            if (Objects.equals(value.getCode(), payChannel)) {
                return value;
            }
        }
        return PAY_WE_CHAT;
    }

    public static Boolean isMedicalInsurance(Integer code) {
        return PAY_ZFB_AL_YB.code.equals(code);
    }

    public static String getNameByCode(Integer code) {
        return Arrays.stream(PayTypeEnum.values()).filter(x -> Objects.equals(code, x.getCode())).findFirst()
                .map(PayTypeEnum::getName).orElse(StringUtils.EMPTY);
    }
}
