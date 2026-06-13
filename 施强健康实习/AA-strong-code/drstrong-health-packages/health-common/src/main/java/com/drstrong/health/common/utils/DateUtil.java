package com.drstrong.health.common.utils;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.time.temporal.TemporalUnit;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * 功能概述：<br>
 * 时间处理工具类 定时任务cron生成等
 * @author guoyongxiang
 */
public class DateUtil {

    /** The Constant YEAR. */
    public static final String YEAR = "year";
    /** The Constant MONTH. */
    public static final String MONTH = "month";
    /** The Constant DAY. */
    public static final String DAY = "day";
    /** The Constant WEEK. */
    public static final String WEEK = "week";
    /** The Constant HOUR. */
    public static final String HOUR = "hour";
    /** The Constant MINUTE. */
    public static final String MINUTE = "minute";
    /** The Constant SECOND. */
    public static final String SECOND = "second";
    /** 中文-年 */
    public static final String YEAR_CN = "年";
    /** 中文-月 */
    public static final String MONTH_CN = "月";
    /** 中文-日 */
    public static final String DAY_CN = "日";
    /**
     * 毫秒-秒换算单位：<code>SECOND_TIME</code>
     */
    public static final int MILLISECOND_UNIT = 1000;
    /**
     * The Constant YEAR_MONTH_FORMAT.<br>
     * yyyy-MM
     */
    public static final String YEAR_MONTH_FORMAT = "yyyy-MM";
    /**
     * The Constant YEAR_MONTH_FORMAT_CN.<br>
     * yyyy年MM月
     */
    public static final String YEAR_MONTH_FORMAT_CN = "yyyy年MM月";
    /**
     * The Constant DATE_TIME_FORMAT.<br>
     * yyyy-MM-dd HH:mm:ss
     */
    public static final String DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";
    /**
     * The Constant DATE_TIME_FORMAT.<br>
     * yyyy-MM-dd HH:mm
     */
    public static final String DATE_TIME = "yyyy-MM-dd HH:mm";
    /**
     * The Constant DAY_TIME_FORMAT.<br>
     * yyyyMMdd
     */
    public static final String DAY_TIME_FORMAT = "yyyyMMdd";
    /**
     * The Constant DATE_TIME_FORMAT_MIN.<br>
     * yyyyMMddHHmmss
     */
    public static final String DATE_TIME_FORMAT_MIN = "yyyyMMddHHmmss";
    /**
     * The Constant DATE_FORMAT.<br>
     * yyyy-MM-dd
     */
    public static final String DATE_FORMAT = "yyyy-MM-dd";
    /**
     * The Constant DATE_FORMAT.BY "/"<br>
     * yyyy/MM/dd
     */
    public static final String DATE_FORMAT_BY_DIAGONAL = "yyyy/MM/dd";
    /**
     * The Constant DATE_FORMAT.<br>
     * yyyy年MM月dd日
     */
    public static final String DATE_FORMAT_CN = "yyyy年MM月dd日";
    /**
     * The Constant DATE_FORMAT.<br>
     * dd
     */
    public static final String DATE_FORMAT_DAY = "dd";
    /**
     * The Constant DATE_WEEK_FORMAT.<br>
     * MM-dd EEEE
     */
    public static final String DATE_WEEK_FORMAT = "MM-dd EEEE";
    /**
     * The Constant TIME_MIN_FORMAT.<br>
     * HH:mm
     */
    public static final String TIME_MIN_FORMAT = "HH:mm";
    /**
     * The Constant MONTH_DAY_FORMAT.<br>
     * MM-dd
     */
    public static final String MONTH_DAY_FORMAT = "MM-dd";
    /**
     * 时间格式转换 Cron表达式：<code>CRON_TIME_FORMAT</code>
     */
    public static final String CRON_TIME_FORMAT = "ss mm HH dd MM ? yyyy";
    public static final String MONTH_DAY_HH_DD_FORMAT = "MM月dd日  HH:mm";
    /**
     * The Constant DATE_FORMAT.<br>
     * MM-dd HH:mm:ss
     */
    public static final String MONTH_DAY_HOUR_MINUTE_SECOND_FORMAT = "MM-dd HH:mm:ss";
    /**
     * The Constant DATE_TIME_FORMAT_IN_COMMA_DATE.<br>
     * yyyy.MM.dd HH:mm:ss
     */
    public static final String DATE_TIME_FORMAT_IN_COMMA_DATE = "yyyy.MM.dd HH:mm:ss";
    /**
     * The Constant DATE_FORMAT_IN_COMMA_DATE.<br>
     * yyyy.MM.dd
     */
    public static final String DATE_FORMAT_IN_COMMA_DATE = "yyyy.MM.dd";

    /**
     * The Constant DATE_FORMAT_A.<br>
     * yyyy-MM-dd 上午/下午
     */
    public static final String DATE_FORMAT_A = "yyyy-MM-dd a";
    private static final Logger LOGGER = LoggerFactory.getLogger(DateUtil.class);

    /**
     * 判断参数是否等于null或者空
     * @param param
     * @return
     */
    public static boolean checkParam(Object param) {
        return null == param || "".equals(param);
    }

    /**
     * 得到当前系统时间:毫秒数
     * @return
     */
    public static long getCurrentTimeMillis() {
        return System.currentTimeMillis();
    }

    /**
     * 得到当前系统时间:无任何格式化
     * @return 格林威治时间
     */
    public static Date getCurrentDate() {
        return new Date(getCurrentTimeMillis());
    }

    /**
     * 得到当前系统时间并转化为字符串：系统默认显示格式
     * @return 系统默认时间显示格式 19位字符串
     */
    public static String getCurrentFormatDateTime() {
        Date date = getCurrentDate();
        SimpleDateFormat dateFormat = new SimpleDateFormat(DateUtil.DATE_TIME_FORMAT);
        return dateFormat.format(date);
    }

    /**
     * 得到当前系统日期并转化为字符串：系统默认显示格式
     * @return 系统默认日期显示格式 10位字符串
     */
    public static String getCurrentFormatDate() {
        Date date = new Date(getCurrentTimeMillis());
        SimpleDateFormat dateFormat = new SimpleDateFormat(DateUtil.DATE_FORMAT);
        return dateFormat.format(date);
    }

    /**
     * 得到当前系统日期和星期并转化为字符串：系统默认显示格式
     * @return 系统默认日期和星期显示格式 15位字符串
     */
    public static String getCurrentFormatDateWeek() {
        Date date = new Date(getCurrentTimeMillis());
        SimpleDateFormat dateFormat = new SimpleDateFormat(DateUtil.DATE_WEEK_FORMAT);
        return dateFormat.format(date);
    }

    /**
     * 得到当前系统时间并转化为字符串：指定显示格式
     * @param pattern e.g.DATE_FORMAT_8 = "yyyyMMdd"; DATE_TIME_FORMAT_14 =
     *        "yyyyMMddHHmmss"; 或者类似于二者的格式 <br>
     *        e.g."yyyyMMddHH"，"yyyyMM"
     * @return
     */
    public static String getCurrentCustomizeFormatDate(String pattern) {
        if (checkParam(pattern)) {
            return "";
        }
        Date date = getCurrentDate();
        SimpleDateFormat dateFormat = new SimpleDateFormat(pattern);
        return dateFormat.format(date);
    }

    /**
     * 输入日期，按照指定格式返回
     * @param date
     * @param pattern e.g.DATE_FORMAT_8 = "yyyyMMdd"; DATE_TIME_FORMAT_14 =
     *        "yyyyMMddHHmmss"; 或者类似于二者的格式 <br>
     *        e.g."yyyyMMddHH"，"yyyyMM"
     * @return
     */
    public static String formatDate(Date date, String pattern) {
        if (checkParam(pattern) || checkParam(date)) {
            return "";
        }
        SimpleDateFormat dateFormat = new SimpleDateFormat(pattern);

        return dateFormat.format(date);
    }

    /**
     * 输入日期，按照指定格式和地区标识符返回
     * @param date
     * @param pattern e.g.DATE_FORMAT_8 = "yyyyMMdd"; DATE_TIME_FORMAT_14 =
     *        "yyyyMMddHHmmss"; 或者类似于二者的格式 <br>
     *        e.g."yyyyMMddHH"，"yyyyMM"
     * @param locale 国家地区， e.g.new Locale("zh","CN","") 中国 Locale.getDefault();
     * @return
     */
    public static String formatDate(Date date, String pattern, Locale locale) {
        if (checkParam(pattern) || checkParam(date)) {
            return "";
        }
        if (checkParam(locale)) {
            locale = Locale.getDefault();
        }
        SimpleDateFormat dateFormat = new SimpleDateFormat(pattern, locale);
        return dateFormat.format(date);
    }

    /**
     * 将时间字符串按照默认格式DATE_FORMAT = "yyyy-MM-dd"，转换为Date
     * @param dateStr
     * @return
     */
    public static Date parseStrToDate(String dateStr) {
        if (checkParam(dateStr)) {
            return null;
        }
        SimpleDateFormat dateFormat = new SimpleDateFormat(DateUtil.DATE_FORMAT);
        return dateFormat.parse(dateStr, new ParsePosition(0));
    }

    /**
     * 将时间字符串按照默认格式DATE_TIME_FORMAT ="yyyy-MM-dd HH:mm:ss",转换为Date
     * @param dateStr
     * @return
     */
    public static Date parseStrToDateTime(String dateStr) {
        if (checkParam(dateStr)) {
            return null;
        }
        SimpleDateFormat dateFormat = new SimpleDateFormat(DateUtil.DATE_TIME_FORMAT);
        return dateFormat.parse(dateStr, new ParsePosition(0));
    }

    /**
     * 将时间字符串按照默认格式DATE_FORMAT = "yyyy-MM-dd"，转换为Calender
     * @param dateStr
     * @return
     */
    public static Calendar parseStrToCalendar(String dateStr) {
        if (checkParam(dateStr)) {
            return null;
        }
        Date date = parseStrToDateTime(dateStr);
        Locale locale = Locale.getDefault();
        Calendar cal = new GregorianCalendar(locale);
        cal.setTime(date);
        return cal;
    }

    /**
     * 将日期字符串转换成日期时间字符串
     * @param dateStr
     * @return
     */
    public static String parseDateStrToDateTimeStr(String dateStr) {
        if (checkParam(dateStr)) {
            return "";
        }
        SimpleDateFormat dateFormat = new SimpleDateFormat(DateUtil.DATE_FORMAT);
        Date date = dateFormat.parse(dateStr, new ParsePosition(0));
        return formatDate(date, DateUtil.DATE_TIME_FORMAT);
    }

    /**
     * 将时间或者时间日期字符串按照指定格式转换为Date
     * @param dateStr
     * @param pattern
     * @return
     */
    public static Date parseStrToCustomPatternDate(String dateStr, String pattern) {
        if (checkParam(pattern) || checkParam(dateStr)) {
            return null;
        }
        SimpleDateFormat dateFormat = new SimpleDateFormat(pattern);
        Date date = dateFormat.parse(dateStr, new ParsePosition(0));
        return date;
    }

    /**
     * 将时间字符串从一种格式转换成另一种格式.
     * @param dateStr e.g. String dateStr = "2006-10-12 16:23:06";
     * @param patternFrom e.g. DatePattern.DATE_TIME_FORMAT
     * @param patternTo e.g. DatePattern.DATE_TIME_FORMAT_14
     * @return
     */
    public static String convertDatePattern(String dateStr, String patternFrom, String patternTo) {
        if (checkParam(patternFrom) || checkParam(patternTo) || checkParam(dateStr)) {
            return "";
        }
        SimpleDateFormat dateFormat = new SimpleDateFormat(patternFrom);
        Date date = dateFormat.parse(dateStr, new ParsePosition(0));
        return formatDate(date, patternTo);
    }

    /**
     * 日期天数增加
     * @param date
     * @param days
     * @return
     */
    public static Date addDays(Date date, int days) {
        if (checkParam(date)) {
            return null;
        }
        if (0 == days) {
            return date;
        }
        Locale locale = Locale.getDefault();
        Calendar calendar = new GregorianCalendar(locale);
        calendar.setTime(date);
        calendar.add(Calendar.DAY_OF_MONTH, days);
        return calendar.getTime();
    }

    /**
     * 日期天数减少
     * @param date
     * @param days
     * @return
     */
    public static Date minusDays(Date date, int days) {
        return addDays(date, 0 - days);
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
     * 日期小时减少
     * @Author fanjd
     * @Date 2017年6月14日
     * @since 1.0.0
     * @param date
     * @param hour
     * @return
     */
    public static Date minusHours(Date date, int hour) {
        return addHours(date, 0 - hour);
    }

    /**
     * 日期分钟增加
     * @param date
     * @param minute
     * @return
     */
    public static Date addMinutes(Date date, int minute) {
        if (checkParam(date)) {
            return null;
        }
        if (0 == minute) {
            return date;
        }
        Locale locale = Locale.getDefault();
        Calendar calendar = new GregorianCalendar(locale);
        calendar.setTime(date);
        calendar.add(Calendar.MINUTE, minute);
        return calendar.getTime();
    }

    /**
     * 日期分钟减少
     * DateUtil.minusMinutes()
     * @Author fanjd
     * @Date 2017年6月19日
     * @since 1.0.0
     * @param date
     * @param minute
     * @return
     */
    public static Date minusMinutes(Date date, int minute) {
        return addMinutes(date, -minute);
    }

    /**
     * 日期秒增加
     * @param date
     * @param seconds
     * @return
     */
    public static Date addSeconds(Date date, int seconds) {
        if (checkParam(date)) {
            return null;
        }
        if (0 == seconds) {
            return date;
        }
        Locale locale = Locale.getDefault();
        Calendar calendar = new GregorianCalendar(locale);
        calendar.setTime(date);
        calendar.add(Calendar.SECOND, seconds);
        return calendar.getTime();
    }

    /**
     * 按时间格式相加
     * @param dateStr 原来的时间
     * @param pattern 时间格式
     * @param type "year"年、"month"月、"day"日、"week"周、 "hour"时、"minute"分、"second"秒
     *        通过常量来设置,e.g.DayInfoUtil.YEAR
     * @param count 相加数量
     * @return
     */
    public static String addDate(String dateStr, String pattern, String type, int count) {
        if (checkParam(dateStr) || checkParam(pattern) || checkParam(type)) {
            return "";
        }
        if (0 == count) {
            return dateStr;
        }
        Date date = parseStrToCustomPatternDate(dateStr, pattern);
        Locale locale = Locale.getDefault();
        Calendar calendar = new GregorianCalendar(locale);
        calendar.setTime(date);

        if (DateUtil.YEAR.equals(type)) {
            calendar.add(Calendar.YEAR, count);
        } else if (DateUtil.MONTH.equals(type)) {
            calendar.add(Calendar.MONTH, count);
        } else if (DateUtil.DAY.equals(type)) {
            calendar.add(Calendar.DAY_OF_MONTH, count);
        } else if (DateUtil.WEEK.equals(type)) {
            calendar.add(Calendar.WEEK_OF_MONTH, count);
        } else if (DateUtil.HOUR.equals(type)) {
            calendar.add(Calendar.HOUR, count);
        } else if (DateUtil.MINUTE.equals(type)) {
            calendar.add(Calendar.MINUTE, count);
        } else if (DateUtil.SECOND.equals(type)) {
            calendar.add(Calendar.SECOND, count);
        } else {
            return "";
        }

        return formatDate(calendar.getTime(), pattern);
    }

    /**
     * 那时间格式相减
     * @param dateStr
     * @param pattern
     * @param type
     * @param count
     * @return
     */
    public static String minusDate(String dateStr, String pattern, String type, int count) {
        return addDate(dateStr, pattern, type, 0 - count);
    }

    /**
     * 日期大小比较
     * @param dateStr1
     * @param dateStr2
     * @param pattern
     * @return
     */
    public static int compareDate(String dateStr1, String dateStr2, String pattern) {
        if (checkParam(dateStr1) || checkParam(dateStr2) || checkParam(pattern)) {
            return 999;
        }
        Date date1 = parseStrToCustomPatternDate(dateStr1, pattern);
        Date date2 = parseStrToCustomPatternDate(dateStr2, pattern);

        return date1.compareTo(date2);
    }

    /**
     * 日期大小比较
     * @param dateOne
     * @param dateOther
     * @return
     *         int
     *         Created on Aug 15, 2007 12:41:30 AM
     */
    public static long compareDate(Date dateOne, Date dateOther) {
        return dateOne.getTime() - dateOther.getTime();
    }

    /**
     * 获取指定时间月份的第一天
     * @name DateUtil.getFirstDayInMonth()
     * @author zhoupeipei
     * @Date 2014-10-19 下午12:15:32
     * @param date
     * @return
     */
    public static Date getFirstDayInMonth(Date date) {
        if (checkParam(date)) {
            return null;
        }
        Locale locale = Locale.getDefault();
        Calendar calendar = new GregorianCalendar(locale);
        calendar.setTime(date);
        int firstDay = calendar.getActualMinimum(Calendar.DAY_OF_MONTH);
        calendar.set(Calendar.DAY_OF_MONTH, firstDay);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();

    }

    /**
     * 获得这个月的第一天
     * @param dateStr
     * @return
     */
    public static String getFirstDayInMonth(String dateStr) {
        if (checkParam(dateStr)) {
            return "";
        }
        Date date = parseStrToDate(dateStr);
        Locale locale = Locale.getDefault();
        Calendar calendar = new GregorianCalendar(locale);
        calendar.setTime(date);
        int firstDay = calendar.getActualMinimum(Calendar.DAY_OF_MONTH);
        calendar.set(Calendar.DAY_OF_MONTH, firstDay);
        return formatDate(calendar.getTime(), DateUtil.DATE_FORMAT);
    }

    /**
     * 获取指定时间月份的最后一天
     * @name DateUtil.getLastDayInMonth()
     * @author zhoupeipei
     * @Date 2014-10-19 下午12:28:39
     * @param date
     * @return
     */
    public static Date getLastDayInMonth(Date date) {
        if (checkParam(date)) {
            return null;
        }
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        int lastDay = calendar.getActualMaximum(Calendar.DAY_OF_MONTH);
        calendar.set(Calendar.DAY_OF_MONTH, lastDay);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }

    /**
     * 获得这个月的最后一天
     * @param dateStr
     * @return
     */
    public static String getLastDayInMonth(String dateStr) {
        if (checkParam(dateStr)) {
            return "";
        }
        Date date = parseStrToDate(dateStr);
        Locale locale = Locale.getDefault();
        Calendar calendar = new GregorianCalendar(locale);
        calendar.setTime(date);
        int lastDay = calendar.getActualMaximum(Calendar.DAY_OF_MONTH);
        calendar.set(Calendar.DAY_OF_MONTH, lastDay);
        return DateUtil.formatDate(calendar.getTime(), DateUtil.DATE_FORMAT);
    }

    /**
     * 获取指定日期的特定星期
     * DateUtil.getDayInWeek()
     * @Author guoyongxiang
     * @Date 2016年4月16日
     * @since 1.0.0
     * @param date
     * @param week e.g. Calendar.MONDAY<br>
     *        indicating the day
     *        of the week. This field takes values
     *        <code>MONDAY</code>, <code>TUESDAY</code>, <code>WEDNESDAY</code>,
     *        <code>THURSDAY</code>, <code>FRIDAY</code>, and
     *        <code>SATURDAY</code>,<code>SUNDAY</code>.
     * @return
     */
    public static Date getDayInWeek(Date date, int week) {
        Locale locale = Locale.getDefault();
        Calendar calendar = new GregorianCalendar(locale);
        // 设定周一为一周的第一天
        calendar.setFirstDayOfWeek(Calendar.MONDAY);
        calendar.setTime(date);
        calendar.set(Calendar.DAY_OF_WEEK, week);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        return calendar.getTime();
    }

    /**
     * 获得这周的第一天,默认返回格式yyyy-MM-dd HH:mm:ss
     * @param dateStr
     * @return
     */
    public static String getFirstDayInWeek(String dateStr) {
        return getFirstDayInWeek(dateStr, DateUtil.DATE_TIME_FORMAT);
    }

    /**
     * 按格式获取每周的第一天
     * DateUtil.getFirstDayInWeek()
     * @Author Amber
     * @Date 2016年7月28日
     * @since 1.0.0
     * @param dateStr
     * @param formatType 返回时间的格式化方式
     * @return
     */
    public static String getFirstDayInWeek(String dateStr, String formatType) {
        if (checkParam(dateStr) && checkParam(formatType)) {
            return "";
        }

        Date date = parseStrToDate(dateStr);
        Locale locale = Locale.getDefault();
        Calendar calendar = new GregorianCalendar(locale);
        calendar.setTime(date);
        int firstDay = calendar.getActualMinimum(Calendar.DAY_OF_WEEK);
        calendar.set(Calendar.DAY_OF_WEEK, firstDay);
        return DateUtil.formatDate(calendar.getTime(), formatType);
    }

    /**
     * 获取当前日期是星期几
     * @param date
     * @return 当前日期是星期几
     */
    public static int getWeekOfDate(Date date) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        int w = cal.get(Calendar.DAY_OF_WEEK) - 1;
        if (w == 0) {
            w = 7;
        }
        return w;
    }

    /** */
    /**
     * 获得这周的最后一天
     * @param dateStr
     * @return
     */
    public static String getLastDayInWeek(String dateStr) {
        if (checkParam(dateStr)) {
            return "";
        }
        Date date = parseStrToDate(dateStr);
        Locale locale = Locale.getDefault();
        Calendar calendar = new GregorianCalendar(locale);
        calendar.setTime(date);
        int lastDay = calendar.getActualMaximum(Calendar.DAY_OF_WEEK);
        calendar.set(Calendar.DAY_OF_WEEK, lastDay);

        return DateUtil.formatDate(calendar.getTime(), DateUtil.DATE_FORMAT);
    }

    /**
     * 时间相加
     * @return
     */
    public static Date addTimeHour(Date date, int minute) {
        if (checkParam(date)) {
            return null;
        }
        if (0 == minute) {
            return date;
        }
        Locale locale = Locale.getDefault();
        Calendar calendar = new GregorianCalendar(locale);
        calendar.setTime(date);
        calendar.add(Calendar.MINUTE, minute);
        return calendar.getTime();
    }

    /**
     * 当前时间：以半小时为单位超过半小时按照一小时算
     * @return
     */
    public static String currentTimeHour() {
        Locale locale = Locale.getDefault();
        Calendar calendar = new GregorianCalendar(locale);
        Date date = getCurrentDate();
        calendar.setTime(date);
        if (calendar.get(Calendar.MINUTE) <= 30) {
            calendar.set(Calendar.MINUTE, 30);
        } else {
            calendar.add(Calendar.HOUR_OF_DAY, 1);
            calendar.set(Calendar.MINUTE, 00);
        }
        return formatDate(calendar.getTime(), DateUtil.TIME_MIN_FORMAT);
    }

    /**
     * 当前时间：以半小时为单位超过半小时按照一小时算
     * @return
     */
    public static String currentTimeHour(String pattern) {
        Locale locale = Locale.getDefault();
        Calendar calendar = new GregorianCalendar(locale);
        Date date = getCurrentDate();
        calendar.setTime(date);
        if (calendar.get(Calendar.MINUTE) <= 30) {
            calendar.set(Calendar.MINUTE, 30);
        } else {
            calendar.add(Calendar.HOUR_OF_DAY, 1);
            calendar.set(Calendar.MINUTE, 00);
        }
        return formatDate(calendar.getTime(), pattern);
    }

    /**
     * 指定起始时间：以半小时为单位超过半小时按照一小时算
     * @return
     */
    public static String specifyTimeHour(String specifyTime) {
        Locale locale = Locale.getDefault();
        Calendar calendar = new GregorianCalendar(locale);
        Date date = parseStrToDateTime(specifyTime);
        calendar.setTime(date);
        if (calendar.get(Calendar.MINUTE) <= 30) {
            calendar.set(Calendar.MINUTE, 30);
            calendar.set(Calendar.SECOND, 00);
            calendar.set(Calendar.MILLISECOND, 0);
        } else {
            calendar.add(Calendar.HOUR_OF_DAY, 1);
            calendar.set(Calendar.MINUTE, 00);
            calendar.set(Calendar.SECOND, 00);
            calendar.set(Calendar.MILLISECOND, 0);
        }
        return formatDate(calendar.getTime(), DateUtil.TIME_MIN_FORMAT);
    }

    /**
     * 指定起始时间：以半小时为单位超过半小时按照一小时算
     * @return
     */
    public static String specifyTimeHour(String specifyTime, String pattern) {
        Locale locale = Locale.getDefault();
        Calendar calendar = new GregorianCalendar(locale);
        Date date = parseStrToDateTime(specifyTime);
        calendar.setTime(date);
        if (calendar.get(Calendar.MINUTE) <= 30) {
            calendar.set(Calendar.MINUTE, 30);
            calendar.set(Calendar.SECOND, 00);
            calendar.set(Calendar.MILLISECOND, 0);
        } else {
            calendar.add(Calendar.HOUR_OF_DAY, 1);
            calendar.set(Calendar.MINUTE, 00);
            calendar.set(Calendar.SECOND, 00);
            calendar.set(Calendar.MILLISECOND, 0);
        }
        return formatDate(calendar.getTime(), pattern);
    }

    /**
     * 按年计算年龄
     * @author guoyongxiang Date: 2014-11-7 上午11:17:46
     * @param birthDay
     * @return
     */
    public static int getAgeByYear(Date birthDay) {
        Calendar cal = Calendar.getInstance();
        int yearNow = cal.get(Calendar.YEAR);
        cal.setTime(birthDay);
        int yearBirth = cal.get(Calendar.YEAR);
        return yearNow - yearBirth;
    }

    /**
     * 按日期计算年龄
     * @author guoyongxiang Date: 2014-11-7 上午11:17:30
     * @param birthDay
     * @return
     * @throws Exception
     */
    public static int getAgeByDay(Date birthDay) throws Exception {
        Calendar cal = Calendar.getInstance();
        if (cal.before(birthDay)) {
            throw new IllegalArgumentException("出生时间大于当前时间!");
        }
        int yearNow = cal.get(Calendar.YEAR);
        int monthNow = cal.get(Calendar.MONTH) + 1;// 注意此处，如果不加1的话计算结果是错误的
        int dayOfMonthNow = cal.get(Calendar.DAY_OF_MONTH);
        cal.setTime(birthDay);

        int yearBirth = cal.get(Calendar.YEAR);
        int monthBirth = cal.get(Calendar.MONTH);
        int dayOfMonthBirth = cal.get(Calendar.DAY_OF_MONTH);
        int age = yearNow - yearBirth;
        if (monthNow <= monthBirth) {
            if (monthNow == monthBirth) {
                // monthNow==monthBirth
                if (dayOfMonthNow < dayOfMonthBirth) {
                    age--;
                }
            } else {
                // monthNow>monthBirth
                age--;
            }
        }
        return age;
    }

    /**
     * 获得两个指定的时间差 单位为毫秒
     * @param startTime
     * @param endTime
     * @return
     */
    public static long getTotalTime(String startTime, String endTime) {
        if (checkParam(startTime) || checkParam(endTime)) {
            return 0;
        }
        Calendar end = parseStrToCalendar(endTime);
        Calendar stard = parseStrToCalendar(startTime);

        return end.getTimeInMillis() - stard.getTimeInMillis();
    }

    /**
     * 获得两个指定的天数差 单位为天
     * @param startTime
     * @param endTime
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
     * 获取时间间隔（HH时mm分ss秒）
     * DateUtil.getDurationStr()

     * @Date 2016年2月1日
     * @since 2.0.0
     * @param start
     * @param end
     * @return
     */
    public static String getDurationStr(long start, long end) {

        long duration = end - start;
        SimpleDateFormat formatter = new SimpleDateFormat("HH时mm分ss秒");
        formatter.setTimeZone(TimeZone.getTimeZone("GMT+00:00"));
        return formatter.format(duration);
    }

    /**
     * 根据开始日期和结束日期得到时间间隔列表
     * @param startDay
     * @param endDay
     * @return
     */
    public static List<String> getDaySlice(Date startDay, Date endDay) {
        int space = getTotalDay(startDay, endDay);
        List<String> spaceList = new ArrayList<>();
        for (int i = 0; i <= space; i++) {
            Date dateSpace = addDays(startDay, i);
            spaceList.add(i, formatDate(dateSpace, DateUtil.DATE_FORMAT));
        }
        return spaceList;
    }

    /**
     * 根据当前日期获取0点的时间
     * @param date
     * @return
     *         Date
     *         Created on Mar 29, 2007 11:10:43 AM
     */
    public static Date convertDate(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 00);
        calendar.set(Calendar.MINUTE, 00);
        calendar.set(Calendar.SECOND, 00);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }

    public static Date dateTimeOffset(Date dateTime) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(dateTime);
        if (calendar.get(Calendar.HOUR_OF_DAY) < 03) {
            if (calendar.get(Calendar.AM_PM) == 0) {
                calendar.setTime(addDays(calendar.getTime(), -1));
            }
        }
        calendar.set(Calendar.HOUR_OF_DAY, 03);
        calendar.set(Calendar.MINUTE, 00);
        calendar.set(Calendar.SECOND, 00);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }

    /**
     * 根据当前日期获取整点的时间
     * @param date
     * @return
     *         Date
     */
    public static Date convertHour(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.MINUTE, 00);
        calendar.set(Calendar.SECOND, 00);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }

    /**
     * Conversion offset.
     * 转化时间偏移格式
     * @param time the time 单位(秒)
     * @return the string
     *         String
     *         Created on Apr 23, 2007 9:18:21 AM
     */
    public static String conversionOffset(Long time) {

        Long leg = time;
        Long hour = leg / 3600;
        Long min = (leg % 3600) / 60;
        Long sec = leg % 60;
        StringBuffer buf = new StringBuffer();
        if (hour < 10) {
            buf.append("0");
        }
        buf.append(leg / 3600);
        buf.append(":");
        if (min < 10) {
            buf.append("0");
        }
        buf.append((leg % 3600) / 60);
        buf.append(":");
        if (sec < 10) {
            buf.append("0");
        }
        buf.append(leg % 60);
        return buf.toString();
    }

    /**
     * 把日期格式化成字符串
     * @param date
     * @param fromat
     * @return
     */
    public static String parseDateToString(Date date, String fromat) {
        SimpleDateFormat dateFormat = new SimpleDateFormat(fromat);
        return dateFormat.format(date);
    }

    /**
     * 根据小时字符串获取小时所在日期
     * @param hourStr
     * @return
     */
    public static Date getHourDate(String hourStr) {
        if (checkParam(hourStr)) {
            return null;
        }
        SimpleDateFormat dateFormat = new SimpleDateFormat(TIME_MIN_FORMAT);
        Date date = dateFormat.parse(hourStr, new ParsePosition(0));

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        calendar.setTime(new Date());
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, 00);
        calendar.set(Calendar.SECOND, 00);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }

    public static int getWeekNum(Date date) {
        int weekDay = 0;
        if (date != null) {
            Calendar c = Calendar.getInstance();
            try {
                c.setTime(date);
                int d = c.get(Calendar.DATE);
                c.set(Calendar.DATE, d - 1);
                weekDay = c.get(Calendar.DAY_OF_WEEK);
            } catch (Exception e) {
                LOGGER.error(e.getMessage(), e);
            }
        }
        return weekDay;
    }

    public static int getWeekDay(Date date, int offset) {
        try {
            Calendar c = Calendar.getInstance();
            c.setTime(date);
            int d = c.get(Calendar.DATE);
            c.set(Calendar.DATE, d + offset);
            return c.get(Calendar.DAY_OF_WEEK);
        } catch (Exception e) {
            LOGGER.error(e.getMessage(), e);
        }
        return 0;
    }

    public static String getWeekDay(String date, String format, String language) {
        int weekDay = 0;
        if (date != null && !"".equals(date)) {
            SimpleDateFormat currF = new SimpleDateFormat(format);
            Calendar c = Calendar.getInstance();
            try {
                Date df = currF.parse(date);
                c.setTime(df);
                int d = c.get(Calendar.DATE);
                c.set(Calendar.DATE, d - 1);
                weekDay = c.get(Calendar.DAY_OF_WEEK);
            } catch (ParseException e) {
                LOGGER.error(e.getMessage(), e);
            }
        }
        return getWeekDay(weekDay, language);
    }

    private static String getWeekDay(int w, String language) {
        String weekDay = "";
        if (w > 0) {
            if (language != null && "zh_CN".equals(language)) {
                switch (w) {
                    case 1:
                        weekDay = "星期一";
                        break;
                    case 2:
                        weekDay = "星期二";
                        break;
                    case 3:
                        weekDay = "星期三";
                        break;
                    case 4:
                        weekDay = "星期四";
                        break;
                    case 5:
                        weekDay = "星期五";
                        break;
                    case 6:
                        weekDay = "星期六";
                        break;
                    case 7:
                        weekDay = "星期日";
                        break;
                    default:
                }
            } else {
                switch (w) {
                    case 1:
                        weekDay = "Monday";
                        break;
                    case 2:
                        weekDay = "Tuesday";
                        break;
                    case 3:
                        weekDay = "Wednesday";
                        break;
                    case 4:
                        weekDay = "Thursday";
                        break;
                    case 5:
                        weekDay = "Friday";
                        break;
                    case 6:
                        weekDay = "Saturday";
                        break;
                    case 7:
                        weekDay = "Sunday";
                        break;
                    default:
                }
            }
        }
        return weekDay;
    }

    public static int getMonthCount(Date start, Date end) {

        if (start == null || end == null || start.compareTo(end) >= 0) {
            return -1;
        }

        // 时分秒清零
        Calendar c1 = Calendar.getInstance();
        c1.setTime(start);
        c1.set(Calendar.HOUR_OF_DAY, 0);
        c1.set(Calendar.MINUTE, 0);
        c1.set(Calendar.SECOND, 0);

        // 时分秒清零
        Calendar c2 = Calendar.getInstance();
        c2.setTime(end);
        c2.set(Calendar.HOUR_OF_DAY, 0);
        c2.set(Calendar.MINUTE, 0);
        c2.set(Calendar.SECOND, 0);

        // 间隔的月数
        int monthCount = 0;

        // 循环增加
        while (true) {

            monthCount++;

            // C1增加一个月
            c1.add(Calendar.MONTH, 1);

            // 相差整月直接返回月数
            if (c1.getTime().compareTo(c2.getTime()) == 0) {

                return monthCount;

                // 相差不是整月
            } else if (c1.getTime().compareTo(c2.getTime()) > 0) {

                return -1;

                // 继续循环
            } else {

                continue;

            }
        }
    }

    /**
     * 判断某两个字符串表示的 日期/时间 的前后关系
     * @param dateStr1
     * @param dateStr2
     * @param formatStr 字符串格式
     * @return 前面的字符串代表的时间比较前、返回true
     */
    public static boolean checkDayBeforeDayByStr(String dateStr1, String dateStr2, String formatStr) {
        try {
            if (StringUtils.isNotBlank(dateStr1) || StringUtils.isNotBlank(dateStr2)) {
                Date d1 = DateUtil.parseStrToCustomPatternDate(dateStr1, formatStr);
                Date d2 = DateUtil.parseStrToCustomPatternDate(dateStr2, formatStr);
                if (d1.before(d2)) {
                    return true;
                }
            }
        } catch (Exception e) {
            LOGGER.error(e.getMessage(), e);
        }
        return false;
    }

    /**
     * <获取目前距离当天结算剩余的秒数>
     * @return int <返回值描述>
     * @Throws 异常信息
     * @History 2015年7月7日 下午7:14:35 by chenlin
     */
    public static int getDayOfSecond() {
        long now = System.currentTimeMillis();
        String date = parseDateToString(new Date(now), DATE_FORMAT);
        Date nowDate = parseStrToCustomPatternDate(date + " 23:59:59", DATE_TIME_FORMAT);
        long maxDay = nowDate.getTime();
        return (int) (maxDay - now) / 1000;
    }

    /**
     * 校验某一时间是否在某一时间段范围内
     * DateUtil.rangeCompare()
     * @Author fangguanhong
     * @Date 2016-2-1
     * @since 1.0.0
     * @param checkTime 校验时间
     * @param rangeStartTime 范围开始时间
     * @param rangeEndTime 范围结束时间
     * @return
     */
    public static boolean rangeCompare(Date checkTime, Date rangeStartTime, Date rangeEndTime) {
        int checkStart = checkTime.compareTo(rangeStartTime);
        int checkEnd = rangeEndTime.compareTo(checkTime);
        return checkStart > 0 && checkEnd > 0;
    }

    /**
     * 返回指定日期的0点日历
     * DateUtil.getStartTime()
     * @Author Amber
     * @Date 2016年8月6日
     * @since 1.0.0
     * @param c 为空时返回当天0点
     * @return
     */
    public static Calendar getStartTime(Calendar c) {
        if (c == null) {
            c = Calendar.getInstance();
        }
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c;
    }

    /**
     * 获取预约时间和结束时间 格式 “9：00~9：30”
     * DateUtil.getBetwnDate()
     * @Author wangzehao
     * @Date 2016年8月9日
     * @since 1.0.0
     * @param date
     * @return
     */
    public static String getBetwnDate(Date date) {
        String startDate = DateUtil.formatDate(date, DateUtil.TIME_MIN_FORMAT);
        String endDate = DateUtil.formatDate(DateUtil.addMinutes(date, 30), DateUtil.TIME_MIN_FORMAT);
        return startDate + "~" + endDate;
    }

    /**
     * 给定秒数，获取对应时长（XX时YY分ZZ秒）
     * DateUtil.convertSecond()
     * @Author Gaoll
     * @Date 2016年8月9日
     * @since HZD-1.0.0
     * @param timeSecond
     * @return
     */
    public static String convertSecond(Long timeSecond) {
        String timeStr = "";
        if (null != timeSecond && timeSecond.longValue() > 0) {
            timeStr = timeSecond < 60 ? timeSecond + "秒"
                    : timeSecond < (60 * 60) ? timeSecond / 60 + "分钟" + timeSecond % 60 + "秒"
                            : timeSecond / 60 / 60 + "小时" + (timeSecond % (60 * 60)) / 60 + "分钟" + (timeSecond % (60 * 60)) % 60 + "秒";
        }
        return timeStr;
    }

    /**
     * 两个时间相差距离多少天多少小时多少分多少秒
     * @param str1 时间参数 1 格式：1990-01-01 12:00:00
     * @param str2 时间参数 2 格式：2009-01-01 12:00:00
     * @return String 返回值为：xx天xx小时xx分xx秒
     */
    public static String getDistanceTime(String str1, String str2) {
        DateFormat df = new SimpleDateFormat(DATE_TIME_FORMAT);
        Date one;
        Date two;
        long day = 0;
        long hour = 0;
        long min = 0;
        long sec = 0;
        try {
            one = df.parse(str1);
            two = df.parse(str2);
            long time1 = one.getTime();
            long time2 = two.getTime();
            long diff;
            if (time1 < time2) {
                diff = time2 - time1;
            } else {
                diff = time1 - time2;
            }
            day = diff / (24 * 60 * 60 * 1000);
            hour = diff / (60 * 60 * 1000) - day * 24;
            min = (diff / (60 * 1000)) - day * 24 * 60 - hour * 60;
            sec = diff / 1000 - day * 24 * 60 * 60 - hour * 60 * 60 - min * 60;
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return (day <= 0 ? "" : (day + "天")) + (hour <= 0 ? "" : (hour + "小时")) + (min <= 0 ? "" : (min + "分")) + (sec <= 0 ? "" : (sec + "秒"));
    }

    /**
     * 给定时间(秒精度)获取对应Unix时间戳
     * DateUtil.dateToDouble()
     * @since 2.8.0
     * @param date
     * @return
     */
    public static double timeToDouble(Date date) {
        return new BigDecimal(date.getTime()).divide(new BigDecimal(1000), BigDecimal.ROUND_HALF_UP).doubleValue();
    }

    /**
     * 给定日期(天精度)获取对应Unix时间戳
     * DateUtil.dateToDouble()
     * @since 2.8.0
     * @param date
     * @return
     */
    public static double dayToDouble(Date date) {
        Date target = DateUtil.convertDate(date);
        return new BigDecimal(target.getTime()).divide(new BigDecimal(1000), BigDecimal.ROUND_HALF_UP).doubleValue();
    }

    /**
     * double转换时间毫秒值
     * @param time
     * @return
     */
    public static long doubleToMillis(double time) {
        return new BigDecimal(time).multiply(new BigDecimal(1000)).longValue();
    }

    /**
     * 判断是否是今年
     * @param date 需要判断的时间
     * @return true 今年, false不是今年
     */
    public static boolean isThisYear(Date date) {
        Calendar now = Calendar.getInstance();
        int thisYear = now.get(Calendar.YEAR);// 今年
        Calendar instance = Calendar.getInstance();
        instance.setTime(date);
        int year = instance.get(Calendar.YEAR);
        return thisYear == year;
    }

 
    /**
     * 时间相减得到天数
     *
     * @param beginDate 开始时间
     * @param endDate   结束时间
     *
     * @return long 相差天数
     */
    public static long getDaySub(Date beginDate, Date endDate) {
        ZoneId zoneId = ZoneId.systemDefault();
        LocalDate localBeginDate = beginDate.toInstant().atZone(zoneId).toLocalDate();
        LocalDate localEndDate = endDate.toInstant().atZone(zoneId).toLocalDate();
        return ChronoUnit.DAYS.between(localBeginDate, localEndDate);
    }
 /**
     * 获取时间区段
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param field 获取区段的类型，如获取月份区间 Calendar.MONTH, 获取日区间： Calendar.DAY_OF_MONTH
     * @param pattern 时间格式
     * @return 时间区段集合(获取月区间之返回月,获取日返回日区间)
     */
    public static List<String> getSectionDates(Date startTime, Date endTime, int field, String pattern) {
        List<String> sectionDate = new ArrayList<>();
        if (Calendar.MONTH == field) {
            startTime = getFirstDayInMonth(startTime);
        } else {
            startTime = convertDate(startTime);
        }
        // 开始时间
        sectionDate.add(formatDate(startTime, pattern));
        Calendar calStart = Calendar.getInstance();
        calStart.setTime(startTime);

        // 结束时间
        Calendar calEnd = Calendar.getInstance();
        calEnd.setTime(endTime);

        // 是否在指定日期之后
        while (endTime.after(calStart.getTime())) {
            // 添加时间量
            calStart.add(field, 1);
            Date time = calStart.getTime();
            if (time.getTime() <= endTime.getTime()) {
                sectionDate.add(formatDate(time, pattern));
            }
        }
        return sectionDate;
    }

    /**
     * 增加时间
     *
     * @param date
     * @param amountToAdd
     * @param unit        java.time.temporal.ChronoUnit
     *
     * @return
     */
    public static Date plus(Date date, long amountToAdd, TemporalUnit unit) {
        Instant instant = date.toInstant();
        ZoneId zone = ZoneId.of("Asia/Shanghai");
        LocalDateTime newDate = LocalDateTime.ofInstant(instant, zone).plus(amountToAdd, unit);
        return Date.from(newDate.atZone(zone).toInstant());
    }

    /**
     *  当前月第一天
     */


    public static String getMonthFirstDay(){
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date());
        calendar.set(Calendar.DAY_OF_MONTH,1);
        calendar.add(Calendar.MONTH,0);
        String format = new SimpleDateFormat("yyyy-MM-dd").format(calendar.getTime());
        return format;
    }


    /**
     * 秒数转天时分秒 或 时分秒
     * @param time 秒数
     * @return 结果
     */
    public static String toDayHoursMinSec(Long time){
        long day = TimeUnit.SECONDS.toDays(time);
        long hours = TimeUnit.SECONDS.toHours(time) - TimeUnit.DAYS.toHours(TimeUnit.SECONDS.toDays(time));
        long minutes = TimeUnit.SECONDS.toMinutes(time) - TimeUnit.HOURS.toMinutes(TimeUnit.SECONDS.toHours(time));
        long seconds = TimeUnit.SECONDS.toSeconds(time) - TimeUnit.MINUTES.toSeconds(TimeUnit.SECONDS.toMinutes(time));

        if(day>0){
            return String.format("%s天%s小时%s分%s秒",day,hours,minutes,seconds);
        }
        if (hours>0){
            return String.format("%s小时%s分%s秒",hours,minutes,seconds);
        }
        if (minutes>0){
            return String.format("%s分%s秒",minutes,seconds);
        }
        return String.format("%s秒",seconds);
    }

    /**
     *
     * @param reserveDate
     * @param reserveDateDetail
     * @return
     */
    public static Date mergeReverseDate(Date reserveDate, Integer reserveDateDetail){
        // 入参 reserveDate 的时分秒都是0   reserveDateDetail 为1,2,3
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(reserveDate);

        // 根据reserveDateDetail设定具体的时间
        switch (reserveDateDetail) {
            case 1:
                calendar.set(Calendar.HOUR_OF_DAY, 8); // 设置小时为8
                calendar.set(Calendar.MINUTE, 0);      // 设置分钟为0
                calendar.set(Calendar.SECOND, 0);      // 设置秒为0
                break;
            case 2:
                calendar.set(Calendar.HOUR_OF_DAY, 14); // 设置小时为14
                calendar.set(Calendar.MINUTE, 0);       // 设置分钟为0
                calendar.set(Calendar.SECOND, 0);       // 设置秒为0
                break;
            case 3:
                calendar.set(Calendar.HOUR_OF_DAY, 22); // 设置小时为22
                calendar.set(Calendar.MINUTE, 0);       // 设置分钟为0
                calendar.set(Calendar.SECOND, 0);       // 设置秒为0
                break;
            default:
                return reserveDate;
        }

        // 返回处理后的Date对象
        return calendar.getTime();
    }

    /**
     * 1-今日，2-昨日，3-本周，4-上周，5-本月，6-上月
     * @param type
     * @return
     */
    public static Map<String,String> typeChangeToDateMap(Integer type){
        Map<String,String> returnMap = new HashMap<>();
        switch (type) {
            case 1:
                getTodayDate(returnMap);
                break;
            case 2:
                getYesterdayDate(returnMap);
                break;
            case 3:
                getWeekDate(returnMap);
                break;
            case 4:
                getPreWeekDate(returnMap);
                break;
            case 5:
                getMonthDate(returnMap);
                break;
            case 6:
                getPreMonthDate(returnMap);
                break;
            default :
                break;
        }
        return returnMap;
    }

    public static Date toDate(LocalDateTime localDateTime) {
        if (localDateTime == null) {
            return null;
        }
        return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    private static void getTodayDate(Map<String, String> returnMap) {
        LocalDate today = LocalDate.now();
        returnMap.put("startDate", today.toString());
        returnMap.put("endDate", today.toString());
    }

    private static void getYesterdayDate(Map<String, String> returnMap) {
        LocalDate yesterday = LocalDate.now().minusDays(1);
        returnMap.put("startDate", yesterday.toString());
        returnMap.put("endDate", yesterday.toString());
    }

    private static void getWeekDate(Map<String, String> returnMap) {
        LocalDate week = LocalDate.now();
        returnMap.put("startDate", week.with(DayOfWeek.MONDAY).toString());
        returnMap.put("endDate", week.with(DayOfWeek.SUNDAY).toString());
    }

    private static void getPreWeekDate(Map<String, String> returnMap) {
        LocalDate preWeek = LocalDate.now().minusWeeks(1);
        returnMap.put("startDate", preWeek.with(DayOfWeek.MONDAY).toString());
        returnMap.put("endDate", preWeek.with(DayOfWeek.SUNDAY).toString());
    }

    private static void getMonthDate(Map<String, String> returnMap) {
        LocalDate month = LocalDate.now();
        returnMap.put("startDate", month.with(TemporalAdjusters.firstDayOfMonth()).toString());
        returnMap.put("endDate", month.with(TemporalAdjusters.lastDayOfMonth()).toString());
    }

    private static void getPreMonthDate(Map<String, String> returnMap) {
        LocalDate preMonth = LocalDate.now().minusMonths(1);
        returnMap.put("startDate", preMonth.with(TemporalAdjusters.firstDayOfMonth()).toString());
        returnMap.put("endDate", preMonth.with(TemporalAdjusters.lastDayOfMonth()).toString());
    }


}
