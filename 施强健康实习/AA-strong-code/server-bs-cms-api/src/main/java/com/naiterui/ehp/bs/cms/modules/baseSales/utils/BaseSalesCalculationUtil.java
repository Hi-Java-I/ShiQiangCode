package com.naiterui.ehp.bs.cms.modules.baseSales.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * @author liping
 * @since 2023/2/16
 */
public class BaseSalesCalculationUtil {

    /**
     * 是否是数字
     * @param str
     * @return
     */
    public static boolean isNumeric(String str) {
        Pattern pattern = Pattern.compile("^[-\\+]?([0-9]+\\.?)?[0-9]+$");
        return pattern.matcher(str).matches();
    }

    /**
     * 是否是部门编号
     * @param str
     * @return
     */
    public static boolean isDeptCode(String str) {
        Pattern pattern = Pattern.compile("^D\\d+$");
        return pattern.matcher(str).matches();
    }

    /**
     * BigDecimal类型价格单位由分转换成元
     * @param sales
     * @return
     */
    public static BigDecimal salesDeal(BigDecimal sales) {
        return sales.divide(BigDecimal.valueOf(100), 3, RoundingMode.HALF_UP);
    }

    /**
     * Long类型价格单位由分转换成元
     * @param sales
     * @return
     */
    public static BigDecimal salesDeal(Long sales) {
        return BigDecimal.valueOf(sales).divide(BigDecimal.valueOf(100), 3, RoundingMode.HALF_UP);
    }

    /**
     * 构建操作人格式
     *
     * @param userId
     * @return
     */
    public static String buildOperatorUser(Long userId) {
        return String.format("CMS-%d", userId);
    }

    /**
     * strList转换成逗号分隔的String
     *
     * @param list
     * @return
     */
    public static String strListChangeToStr(List<String> list) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            sb.append(list.get(i));
            if (i != list.size() - 1) {
                sb.append(",");
            }
        }
        return sb.toString();
    }

    /**
     * longList转换成逗号分隔的String
     *
     * @param list
     * @return
     */
    public static String longListChangeToStr(List<Long> list) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            sb.append(list.get(i));
            if (i != list.size() - 1) {
                sb.append(",");
            }
        }
        return sb.toString();
    }

    /**
     * longSet转换成逗号分隔的String
     *
     * @param set
     * @return
     */
    public static String longSetChangeToStr(Set<Long> set) {
        List<Long> list = new ArrayList<>(set);
        return longListChangeToStr(list);
    }

}
