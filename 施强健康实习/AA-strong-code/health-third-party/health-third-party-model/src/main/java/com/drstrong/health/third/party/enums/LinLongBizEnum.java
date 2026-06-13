package com.drstrong.health.third.party.enums;

import cn.hutool.core.text.CharSequenceUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Collections;
import java.util.Objects;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/19 20:34
 */
@Getter
@AllArgsConstructor
public enum LinLongBizEnum {
    WAIT_OCR(1, 1, "待OCR认证"),
    FAILED_OCR(2, 3, "OCR失败"),
    WAIT_BUSINESS_LOAD(3, 1, "待业务加载"),
    FAIL_BUSINESS_LOAD(4, 3, "业务加载失败"),
    SUCCESS_BUSINESS_LOAD(5, 2, "业务加载成功"),
    ;
    private final Integer value;
    private final Integer strongValue;
    private final String description;

    public static String getDescriptionByValue(Integer value) {
        return Arrays.stream(LinLongBizEnum.values()).filter(x -> Objects.equals(value, x.getValue())).findFirst()
                .map(LinLongBizEnum::getDescription).orElse(CharSequenceUtil.EMPTY);
    }

    public static Integer getStrongValueByValue(Integer value) {
        return Arrays.stream(LinLongBizEnum.values()).filter(x -> Objects.equals(value, x.getValue())).findFirst()
                .map(LinLongBizEnum::getStrongValue).orElse(value);
    }

    public static boolean isStrongFailed(Integer value) {
        return Arrays.asList(FAILED_OCR.getValue(), FAIL_BUSINESS_LOAD.getValue()).contains(value);
    }

    public static boolean isStrongIng(Integer value) {
        return Arrays.asList(WAIT_OCR.getValue(), WAIT_BUSINESS_LOAD.getValue()).contains(value);
    }

    public static boolean isStrongSuccess(Integer value) {
        return Objects.equals(SUCCESS_BUSINESS_LOAD.getValue(), value);
    }

    public static boolean isSuccessBusinessLoad(Integer code) {
        return SUCCESS_BUSINESS_LOAD.value.equals(code);
    }
}
