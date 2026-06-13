package com.drstrong.health.order.utils;

import java.math.BigDecimal;

public class BigDecimalUtil {

    private BigDecimalUtil() {
    }

    static BigDecimal hundred = new BigDecimal("100");
    static BigDecimal thousand = new BigDecimal("1000");


    public static Long yuan2Fen(BigDecimal bigDecimal) {
        return bigDecimal.multiply(hundred).longValue();
    }

    public static BigDecimal yuan2FenBigDecimal(BigDecimal bigDecimal) {
        return bigDecimal.multiply(hundred);
    }

    public static BigDecimal fen2Yuan(Long fen) {
        BigDecimal yuan = BigDecimal.valueOf(fen).divide(hundred);
        return yuan.setScale(2, BigDecimal.ROUND_HALF_UP);
    }

    public static BigDecimal fen2Yuan(Integer fen) {
        BigDecimal yuan = BigDecimal.valueOf(fen).divide(hundred);
        return yuan.setScale(2, BigDecimal.ROUND_HALF_UP);
    }

    public static BigDecimal fen2Yuan(BigDecimal g) {
        BigDecimal yuan = g.divide(hundred);
        return yuan.setScale(2, BigDecimal.ROUND_HALF_UP);
    }

    public static Long g2mg(BigDecimal bigDecimal) {
        return bigDecimal.multiply(thousand).longValue();
    }

    public static BigDecimal mg2g(Long mg) {
        BigDecimal yuan = BigDecimal.valueOf(mg).divide(thousand);
        return yuan.setScale(2, BigDecimal.ROUND_HALF_UP);
    }

    public static BigDecimal fen2YuanRound4(BigDecimal fen) {
        BigDecimal yuan = fen.divide(hundred);
        return yuan.setScale(4, BigDecimal.ROUND_HALF_UP);
    }

    /**
     * bigDecimal四舍五入转为Integer
     *
     * @param bigDecimal
     * @return
     */
    public static Integer bigDecimalToInteger(BigDecimal bigDecimal) {
        bigDecimal = bigDecimal.setScale(0, BigDecimal.ROUND_HALF_UP);
        return bigDecimal.intValue();
    }

}
