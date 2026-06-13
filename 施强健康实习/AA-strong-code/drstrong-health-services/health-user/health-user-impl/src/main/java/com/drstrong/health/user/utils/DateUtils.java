package com.drstrong.health.user.utils;

import java.sql.Timestamp;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Locale;

public class DateUtils {
    public static final String DATE_FORMAT = "yyyy-MM-dd";

    public static final String DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";

    public static final String DAY_TIME_FORMAT = "yyyyMMdd";

    public static String parseDateToString(Date date, String fromat) {
        SimpleDateFormat dateFormat = new SimpleDateFormat(fromat);
        return dateFormat.format(date);
    }

    public static Date parseStrToCustomPatternDate(String dateStr, String pattern) {
        if (checkParam(pattern) || checkParam(dateStr)) {
            return null;
        }
        SimpleDateFormat dateFormat = new SimpleDateFormat(pattern);
        return dateFormat.parse(dateStr, new ParsePosition(0));
    }

    public static boolean checkParam(Object param) {
        return null == param || "".equals(param);
    }

    public static int getDayOfSecond() {
        long now = System.currentTimeMillis();
        String date = parseDateToString(new Date(now), DATE_FORMAT);
        Date nowDate = parseStrToCustomPatternDate(date + " 23:59:59", DATE_TIME_FORMAT);
        long maxDay = nowDate.getTime();
        return (int) (maxDay - now) / 1000;
    }

    /**
     * 获得两个指定的天数差 单位为天
     * @param startDay
     * @param endDay
     * @return
     */
    public static int getTotalDay(Date startDay, Date endDay) {
        if (checkParam(startDay) || checkParam(endDay)) {
            return 0;
        }
        Locale locale = Locale.getDefault();
        Calendar start = new GregorianCalendar(locale);
        Calendar end = new GregorianCalendar(locale);
        start.setTime(startDay);
        end.setTime(endDay);
        int y = end.get(Calendar.YEAR) - start.get(Calendar.YEAR);
        if (y != 0) {
            return end.get(Calendar.DAY_OF_YEAR) - start.get(Calendar.DAY_OF_YEAR) + 365 * y;
        } else {
            return end.get(Calendar.DAY_OF_YEAR) - start.get(Calendar.DAY_OF_YEAR);
        }
    }

    /**
     * 日期小时增加
     * @param date
     * @param hours
     * @return
     */
    public static Date addHours(Date date, int hours) {
        if (checkParam(date)) {
            return null;
        }
        if (0 == hours) {
            return date;
        }
        Locale locale = Locale.getDefault();
        Calendar calendar = new GregorianCalendar(locale);
        calendar.setTime(date);
        calendar.add(Calendar.HOUR_OF_DAY, hours);
        return calendar.getTime();
    }

    /**
     * 得到当前系统时间:毫秒数
     * @return
     */
    public static long getCurrentTimeMillis() {
        return System.currentTimeMillis();
    }



    /**
     * 得到当前系统日期并转化为字符串：系统默认显示格式
     * @return 系统默认日期显示格式 10位字符串
     */
    public static String getCurrentFormatDate() {
        Date date = new Date(getCurrentTimeMillis());
        SimpleDateFormat dateFormat = new SimpleDateFormat(DateUtils.DATE_FORMAT);
        return dateFormat.format(date);
    }

    public static Date getLocalDateDayStartConvertToDate(LocalDate localDate) {
        LocalDateTime dayStartDateTime = LocalDateTime.of(localDate, LocalTime.MIN);
        return localDateTimeConvertToDate(dayStartDateTime);
    }

    public static Date getLocalDateDayEndConvertToDate(LocalDate localDate) {
        LocalDateTime dayEndDateTime = LocalDateTime.of(localDate, LocalTime.MAX);
        return localDateTimeConvertToDate(dayEndDateTime);
    }
    public static Date localDateTimeConvertToDate(LocalDateTime localDateTime){
        Timestamp timestamp = Timestamp.valueOf(localDateTime);
        return new Date(timestamp.getTime());
    }

}
