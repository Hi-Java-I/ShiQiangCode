package com.drstrong.health.common.utils;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.time.DateUtils;

import java.text.ParseException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;

/**
 * @ClassName: HealthLocalDateUtil
 * @Author:fant
 * @Description: 日期处理类
 * @Date:Create in 18:55 2019/7/16
 */
@Slf4j
public class HealthLocalDateUtil {

    private HealthLocalDateUtil() {}

    public static final String HHmmss_DF = "HH:mm:ss";

    public static final String HHmm_DF = "HH:mm";

    public static final String yyyyMM_DF = "yyyyMM";

    public static final String yyyyMMdd_DF = "yyyyMMdd";

    public static final String yyyyMMdd2_DF = "yyyy年MM月dd日";

    public static final String yyyyMMddHHmmss_DF = "yyyyMMdd HH:mm:ss";

    public static final String yyyyMMddHHmm_DF = "yyyyMMdd HH:mm";

    public static final String yyyy_MM_ddHHmmss_DF = "yyyy-MM-dd HH:mm:ss";

    public static final String yyyyMMddHHmmss = "yyMMddHHmmss";

    public static final String yyMMddHHmm = "yyMMddHHmm";

    public static final String ONE_DAY_FIRST_TIME = " 00:00:00";
    public static final String ONE_DAY_LAST_TIME = " 23:59:59";

    public static final String TIME_SUFFIX = ":00";

    /**
     * LocalDateTime--->Date
     *
     * @return
     */
    public static Date localDateTimeToDate(LocalDateTime localDateTime) {
        return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * LocalDate--->Date
     *
     * @return
     */
    public static Date localDateToDate(LocalDate localDate) {
        return Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    /**
     * LocalDateTime---->LocalDate
     *
     * @param localDateTime
     * @return
     */
    public static LocalDate localDateTimeToLocalDate(LocalDateTime localDateTime) {
        return localDateTime.toLocalDate();
    }

    /**
     * LocalDate---->LocalDateTime
     *
     * @param localDate
     * @return
     */
    public static LocalDateTime localDateToLocalDateTime(LocalDate localDate) {
        return localDate.atStartOfDay();
    }

    /**
     * date--->LocalDate
     *
     * @param date
     * @return
     */
    public static LocalDate dateToLocalDate(Date date) {
        return LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault()).toLocalDate();
    }

    /**
     * date--->LocalDateTime
     *
     * @param date
     * @return
     */
    public static LocalDateTime dateToLocalDateTime(Date date) {
        return LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
    }

    /**
     * 格式化localDateTime,格式方式：yyyy-MM-dd HH:mm:ss
     *
     * @param time
     * @param pattern
     * @return
     */
    public static String formatLocalDate(LocalDateTime time, String pattern) {
        DateTimeFormatter df = DateTimeFormatter.ofPattern(pattern);
        String format = df.format(time);
        return format;
    }


    public static String formatDate(Date date, String pattern) {
        if (null == date) {
            log.info("formatDate方法中参数date为空！");
            return null;
        }
        LocalDateTime localDateTime = HealthLocalDateUtil.dateToLocalDateTime(date);
        String format = HealthLocalDateUtil.formatLocalDate(localDateTime, pattern);
        return format;
    }


    /**
     * 日期格式为yyyyMMdd
     *
     * @param date
     * @return
     */
    public static DayOfWeek getWeek(String date, String pattern) {
        Date parseDate = HealthLocalDateUtil.parseStringToDate(date, pattern);
        LocalDate localDate = HealthLocalDateUtil.dateToLocalDate(parseDate);
        return localDate.getDayOfWeek();
    }

    /**
     * 将string格式话为date
     *
     * @param date
     * @param pattern
     * @return
     */
    public static Date parseStringToDate(String date, String pattern) {
        Date parseDate = null;
        try {
            parseDate = DateUtils.parseDate(date, pattern);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return parseDate;
    }

    public static LocalDateTime parseStringToLocalDateTime(String date, String pattern) {
        LocalDateTime localDateTime = null;
        try {
            Date parseDate = DateUtils.parseDate(date, pattern);
            localDateTime = HealthLocalDateUtil.dateToLocalDateTime(parseDate);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return localDateTime;
    }

}
