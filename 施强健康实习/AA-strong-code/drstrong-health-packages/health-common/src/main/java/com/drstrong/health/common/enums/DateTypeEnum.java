package com.drstrong.health.common.enums;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * 医生团队 时间类型
 * @author gujiadi@cnstrong.cn
 * @date 2023/3/14
 */
public enum DateTypeEnum {

    CUSTOM(0, "自定义"),
    TODAY(1, "今日"),
    YESTERDAY(2, "昨日"),
    THIS_WEEK(3, "本周"),
    LAST_WEEK(4, "上周"),
    THIS_MONTH(5, "本月"),
    LAST_MONTH(6, "上月"),
    ALL(10, "累计");

    private final Integer value;
    private final String description;

    DateTypeEnum(Integer value, String description) {
        this.value = value;
        this.description = description;
    }

    public static String getDescriptionByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst()
                .map(DateTypeEnum::getDescription).orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }

    public static DateTypeEnum getByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getValue(), value)).findFirst().orElseThrow(() -> new NoSuchElementException("没有找到对应的枚举！"));
    }

    public Integer getValue() {
        return value;
    }

    public String getDescription() {
        return description;
    }

    public static Boolean needQoq(Integer value) {
        return Objects.equals(YESTERDAY.getValue(), value) || Objects.equals(LAST_WEEK.getValue(), value) || Objects.equals(THIS_MONTH.getValue(), value) || Objects.equals(LAST_MONTH.getValue(), value);
    }

    public static Boolean needTrend(Integer value) {
        return Objects.equals(THIS_WEEK.getValue(), value) || Objects.equals(LAST_WEEK.getValue(), value) || Objects.equals(THIS_MONTH.getValue(), value) || Objects.equals(LAST_MONTH.getValue(), value);
    }

    /**
     * 环比计算
     *
     * @param currentPeriod  本期
     * @param previousPeriod 上期
     * @return 环比增长率
     */
    public static BigDecimal qoqCalculation(BigDecimal currentPeriod, BigDecimal previousPeriod, Integer dateType) {
        //环比增长率=(本期数-上期数)/上期数×100%
        return DateTypeEnum.needQoq(dateType) ?
                BigDecimal.ZERO.equals(currentPeriod) && (BigDecimal.ZERO.equals(previousPeriod) || previousPeriod == null) ?
                        new BigDecimal(0) : previousPeriod == null || BigDecimal.ZERO.equals(previousPeriod) ?
                        new BigDecimal(100) : currentPeriod.subtract(previousPeriod).multiply(new BigDecimal(100)).divide(previousPeriod, 2, BigDecimal.ROUND_HALF_UP)
                : null;
    }

}
