package com.drstrong.health.order.utils;

import java.math.BigDecimal;

public class PrescriptionUtil {

    private PrescriptionUtil() {}

    static BigDecimal thousand = new BigDecimal("1000");


    /**
     * 计算中药处方价格
     * @param price    每克药价 （分）
     * @param quantity 每帖毫克数
     * @param postsNum 帖数
     * @return 处方总价 （分）
     */
    public static BigDecimal calChinesePrice(BigDecimal price, Integer quantity, Integer postsNum){
        //每贴价格若小于分，则取1分钱
        BigDecimal onePostsPrice = NumberUtils.bigDecimalMultiply(price, quantity);

        //单位 分*1000
        onePostsPrice = NumberUtils.compareBigDecimal(onePostsPrice, thousand) ? thousand : onePostsPrice;

        //return 分
        return NumberUtils.bigDecimalDivide(NumberUtils.bigDecimalMultiply(onePostsPrice, postsNum), thousand, 0);
    }

}
