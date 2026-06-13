package com.naiterui.ehp.bs.doctor.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.utils.date.DateUtil;

/**
 * Created by 王泽浩 on 2016/11/10.
 * 签到日期相关工具
 */
public class DoctorSignDateUtil {

    /**
     * 获取自然周的数据
     * @return 返回自然周七天的日期
     */
    public static List<String> getDateInWeek() {
        List<String> list = Lists.newArrayList();
        Calendar calendar = Calendar.getInstance();
        while (calendar.get(Calendar.DAY_OF_WEEK) != Calendar.MONDAY) {
            calendar.add(Calendar.DATE, -1);
        }
        for (int i = 0; i < 7; i++) {
            list.add(DateUtil.formatDate(calendar.getTime(), DateUtil.DATE_FORMAT));
            calendar.add(Calendar.DATE, 1);
        }
        return list;
    }

    /**
     * 获取本月全部日期yyyy-MM-dd
     * @param date 获取那个月的数据
     * @return 返回月的全部日期
     */
    public static List<String> getDateInMonth(Date date) {
        List<String> list = Lists.newArrayList();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.DATE, 1);
        int month = calendar.get(Calendar.MONTH);
        while (calendar.get(Calendar.MONTH) == month) {
            list.add(DateUtil.formatDate(calendar.getTime(), DateUtil.DATE_FORMAT));
            calendar.add(Calendar.DATE, 1);
        }
        return list;
    }

    /**
     * 获取本月日期
     * @param date
     * @return 返回yyyy-mm
     */
    public static String getToMonth(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        return DateUtil.formatDate(calendar.getTime(), DateUtil.YEAR_MONTH_FORMAT);
    }

    /**
     * 获取某月第一天是周几
     * @param date 时间
     * @return
     */
    public static int getFirstDayOfTheWeek(Date date) {
        String dateStr = DateUtil.formatDate(date, DateUtil.YEAR_MONTH_FORMAT) + "-01";// 格式化某个月一号
        int weekOfDate = DateUtil.getWeekOfDate(DateUtil.parseStrToCustomPatternDate(dateStr, DateUtil.DATE_FORMAT));
        return weekOfDate;
    }

    /**
     * 获取今天日期
     * @return 今天日期 yyyy-mm-dd
     */
    public static String getToday() {
        Calendar calendar = Calendar.getInstance();
        return DateUtil.formatDate(calendar.getTime(), DateUtil.DATE_FORMAT);
    }

    /**
     * 获取明天日期
     * @return 返回明天日期yyyy-mm-dd
     */
    public static String getTomorrow() {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DATE, 1);
        return DateUtil.formatDate(calendar.getTime(), DateUtil.DATE_FORMAT);
    }

    /**
     * 获取昨天日期
     * @return 返回昨天日期yyyy-mm-dd
     */
    public static String getYesterday() {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DATE, -1);
        return DateUtil.formatDate(calendar.getTime(), DateUtil.DATE_FORMAT);
    }

    /**
     * 判断是否是将来
     * @param date 传入时间，判断是不是将来 yyyy-mm-dd
     * @return 如果是将来，返回true，如果不是，返回false
     */
    public static boolean isFuture(String date) throws ParseException {
        SimpleDateFormat dateFormat = new SimpleDateFormat(DateUtil.DATE_FORMAT);
        Date parse = dateFormat.parse(date);
        int i = parse.compareTo(new Date());
        return i == 1;
    }

    /**
     * 时间比较大小，如果sourceDate大于tageDate，返回true，否则返回false
     * @param sourceDate
     * @param tageDate 要比较的时间
     * @return a negative integer, zero, or a positive integer as this object is less than, equal
     *         to, or greater than the specified object.
     */
    public static int compare(String sourceDate, String tageDate) throws ParseException {
        SimpleDateFormat dateFormat = new SimpleDateFormat(DateUtil.DATE_FORMAT);
        Date dateTime1 = dateFormat.parse(sourceDate);
        Date dateTime2 = dateFormat.parse(tageDate);
        return dateTime1.compareTo(dateTime2);
    }

    /**
     * 判断是否昨天，如果是昨天返回true，否则返回false
     * @param date 时间
     * @return 如果是昨天返回true，否则返回false
     */
    public static boolean isYesterday(Date date) {
        String formatDate = DateUtil.formatDate(date, DateUtil.DATE_FORMAT);
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DATE, -1);
        String yesterdayStr = DateUtil.formatDate(calendar.getTime(), DateUtil.DATE_FORMAT);
        return yesterdayStr.equals(formatDate);
    }

    /**
     * 传入时间判断是不是今天
     * @param date 需要判断的时间
     * @return 如果是今天返回true 否则返回false
     */
    public static boolean isToday(String date) {
        String today = DateUtil.formatDate(new Date(), DateUtil.DATE_FORMAT);
        return date.equals(today);
    }

    /**
     * 根据时间获取上月时间
     * @param date 获取那个月的上月时间
     * @return 上月时间 yyyy-mm
     */
    public static String getLastDate(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.MONTH, -1);
        return DateUtil.formatDate(calendar.getTime(), DateUtil.YEAR_MONTH_FORMAT);
    }

    /**
     * 根据时间获取下月时间
     * @param date 获取那个月的下月时间
     * @return 下月的时间 yyyy-mm
     */
    public static String getNextDate(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.MONTH, 1);
        return DateUtil.formatDate(calendar.getTime(), DateUtil.YEAR_MONTH_FORMAT);
    }

    /**
     * 根据时间判断是不是本周的时间
     * @param date 时间yyyy-mm-dd
     * @return 是本周返回true 不是本周时间返回false
     */
    public static boolean isTheWeek(String date) {
        List<String> nowWeekDate = DoctorSignDateUtil.getDateInWeek();
        return nowWeekDate.contains(date);
    }
}
