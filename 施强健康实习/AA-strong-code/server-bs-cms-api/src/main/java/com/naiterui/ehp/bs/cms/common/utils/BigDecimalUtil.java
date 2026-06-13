package com.naiterui.ehp.bs.cms.common.utils;

import java.math.BigDecimal;

public class BigDecimalUtil {

    static BigDecimal hundred = new BigDecimal("100");


    public static Long Y2F(BigDecimal bigDecimal) {
        return bigDecimal.multiply(hundred).longValue();
    }

    public static BigDecimal F2Y(Long fen) {
        BigDecimal yuan = BigDecimal.valueOf(fen).divide(hundred);
        return yuan.setScale(2, BigDecimal.ROUND_HALF_UP);
    }
    private BigDecimalUtil() {
    }

    public static Integer IY2F(BigDecimal bigDecimal) {
        return bigDecimal.multiply(hundred).intValue();
    }

    public static Long LY2F(BigDecimal bigDecimal) {
        return bigDecimal.multiply(hundred).longValue();
    }


    public static BigDecimal F2Y(Integer fen) {
        BigDecimal yuan = BigDecimal.valueOf(fen).divide(hundred);
        return yuan.setScale(2, BigDecimal.ROUND_HALF_UP);
    }

    public static BigDecimal F2Y(BigDecimal fen) {
        BigDecimal yuan = fen.divide(hundred);
        return yuan.setScale(2, BigDecimal.ROUND_HALF_UP);
    }

    public static BigDecimal intMultiply(Integer i1 ,Integer i2){
        return BigDecimal.valueOf(i1).multiply(BigDecimal.valueOf(i2));
    }

    public static BigDecimal intMultiply(BigDecimal i1 ,Integer i2){
        return i1.multiply(BigDecimal.valueOf(i2));
    }
}
