package cn.strong.letao.work.task.utils;

import java.util.Date;

/**
 * @author: dongzhengbei
 * @since: 2022.07.22 11:07
 */
public class DateUtil {
    private DateUtil() {}

    public static final String YMD_DASH = "yyyy-MM-dd";
    public static final String YMD_HSM="yyyy-MM-dd HH:mm:ss";

    /**
     * 计算两个日期相差多少秒
     */
    public static long diffSecond(Date d1,Date d2){
        return d1.getTime()/1000-d2.getTime()/1000;
    }

}
