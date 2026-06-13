package com.naiterui.ehp.bs.recommend.util;

import cn.hutool.core.lang.Assert;

import java.math.BigDecimal;

public class BigDecimalUtil {

    static BigDecimal hundred = new BigDecimal("100");
    static BigDecimal thousand = new BigDecimal("1000");


    public static Long Y2F(BigDecimal bigDecimal) {
        return bigDecimal.multiply(hundred).longValue();
    }

    public static BigDecimal Y2FDecimal(BigDecimal bigDecimal) {
        return bigDecimal.multiply(hundred);
    }

    public static BigDecimal F2Y(Long fen) {
        BigDecimal yuan = BigDecimal.valueOf(fen).divide(hundred);
        return yuan.setScale(2, BigDecimal.ROUND_HALF_UP);
    }

    public static BigDecimal F2Y(BigDecimal fen) {
        BigDecimal yuan = fen.divide(hundred);
        return yuan.setScale(2, BigDecimal.ROUND_HALF_UP);
    }

    public static Long g2mg(BigDecimal bigDecimal) {
        return bigDecimal.multiply(thousand).longValue();
    }

    public static BigDecimal g2mgAsBigDecimal(BigDecimal bigDecimal) {
        Assert.notNull(bigDecimal, "参数不能为空");
        return bigDecimal.multiply(thousand);
    }

    public static BigDecimal mg2g(Long mg) {
        BigDecimal yuan = BigDecimal.valueOf(mg).divide(thousand);
        return yuan.setScale(2, 4);
    }

    public static BigDecimal mg2g(BigDecimal mg) {
        BigDecimal yuan = mg.divide(thousand);
        return yuan.setScale(2, 4);
    }
}
