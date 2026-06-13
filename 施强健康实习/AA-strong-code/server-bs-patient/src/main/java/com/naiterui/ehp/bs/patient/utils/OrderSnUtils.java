package com.naiterui.ehp.bs.patient.utils;

import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bp.utils.date.DateUtil;

/**
 * <P>功能描述 : 订单号生成工具类 </P>
 * <P>Method Name : OrderSnUtils </P>
 * <P>Author : 王泽浩 </P>
 * <P>E-Mail : 1028625100@qq.com </P>
 * <P>Date : 2017-04-01 11:06:55</P>
 * @since 2.7
 */
public class OrderSnUtils {

    /**
     * The constant VIDEO_ORDER_SUFF.
     */
    private static final String VIDEO_ORDER_SUFF = "V";

    /**
     * The constant DER_LENGTH.
     */
    private static final int DER_LENGTH = 4;

    /**
     * The constant FN_LENGTH.
     */
    private static final int FN_LENGTH = 5;

    /**
     * The constant DATE_FORMAT.
     */
    private static final String DATE_FORMAT = "yyyyMMdd";

    /**
     * 创建订单 V 0013 20160722 00001
     * OrderSnUtils.createOrderSn()
     * @param departmentId the department id
     * @return string
     * @Author YongYang
     * @Date 2016年7月22日
     * @since 1.0.0
     */
    public static String createOrderSn(Integer departmentId) {
        StringBuilder sb = new StringBuilder();
        sb.append(VIDEO_ORDER_SUFF);

        // 科室段
        String depStr = fillStr(departmentId.toString(), DER_LENGTH);
        sb.append(depStr);

        // 时间段
        String dateStr = DateUtil.getCurrentCustomizeFormatDate(DATE_FORMAT);
        sb.append(dateStr);

        // 生成当天科室递增数
        Long num = RedisUtil.keyOps().incr(sb.toString());

        String tradeNo = fillStr(num.toString(), FN_LENGTH);
        sb.append(tradeNo);
        return sb.toString();
    }

    /**
     * 补零
     * OrderSnUtils.fillStr()
     * @param str the str
     * @param length the length
     * @return string
     * @Author YongYang
     * @Date 2016年7月22日
     * @since 1.0.0
     */
    private static String fillStr(String str, int length) {
        StringBuilder sb = new StringBuilder();
        int left = length - str.length();
        for (int i = 0; i < left; i++) {
            sb.append("0");
        }
        sb.append(str);
        return sb.toString();
    }

}
