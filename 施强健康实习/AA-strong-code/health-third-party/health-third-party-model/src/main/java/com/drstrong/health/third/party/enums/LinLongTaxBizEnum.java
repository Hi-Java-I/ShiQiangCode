package com.drstrong.health.third.party.enums;

import cn.hutool.core.text.CharSequenceUtil;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/19 21:35
 */
@Getter
@AllArgsConstructor
public enum LinLongTaxBizEnum {
    WAIT(1, 1, "待提交"),
    FAIL(3, 3, "登记失败"),
    ING(4, 1, "登记中"),
    SUCCESS(5, 2, "登记成功"),
    ;
    private final Integer value;
    private final Integer strongValue;
    private final String description;

    public static String getDescriptionByValue(Integer value) {
        return Arrays.stream(LinLongTaxBizEnum.values()).filter(x -> Objects.equals(value, x.getValue())).findFirst()
                .map(LinLongTaxBizEnum::getDescription).orElse(CharSequenceUtil.EMPTY);
    }

    public static String getDescriptionByStrongValue(Integer value) {
        return Arrays.stream(LinLongTaxBizEnum.values()).filter(x -> Objects.equals(value, x.getStrongValue())).findFirst()
                .map(LinLongTaxBizEnum::getDescription).orElse(CharSequenceUtil.EMPTY);
    }

    public static Integer getStrongValueByValue(Integer value) {
        return Arrays.stream(LinLongTaxBizEnum.values()).filter(x -> Objects.equals(value, x.getValue())).findFirst()
                .map(LinLongTaxBizEnum::getStrongValue).orElse(value);
    }

    public static boolean isWait(Integer code) {
        return Objects.equals(WAIT.value, code);
    }

    public static boolean isFail(Integer code) {
        return Objects.equals(FAIL.value, code);
    }

    public static boolean isIng(Integer code) {
        return Objects.equals(ING.value, code);
    }

    public static boolean isSuccess(Integer code) {
        return Objects.equals(SUCCESS.value, code);
    }
}
