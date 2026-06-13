package com.naiterui.ehp.bs.cms.common.utils;

import com.naiterui.ehp.bs.cms.common.vo.NewPageParamsVO;
import org.apache.commons.lang3.StringUtils;

import java.text.ParseException;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.time.temporal.TemporalUnit;
import java.util.*;

/**
 * <pre>
 *
 * </pre>
 *
 * @author 王泽浩
 * @date 2019-06-04 17:03
 * @since 1.0.0
 */
public class DateUtils {
    /**
     * The Constant YEAR.
     */
    public static final String YEAR = "year";
    /**
     * The Constant MONTH.
     */
    public static final String MONTH = "month";
    /**
     * The Constant DAY.
     */
    public static final String DAY = "day";
    /**
     * The Constant WEEK.
     */
    public static final String WEEK = "week";
    /**
     * The Constant HOUR.
     */
    public static final String HOUR = "hour";
    /**
     * The Constant MINUTE.
     */
    public static final String MINUTE = "minute";
    /**
     * The Constant SECOND.
     */
    public static final String SECOND = "second";
    /**
     * 中文-年
     */
    public static final String YEAR_CN = "年";
    /**
     * 中文-月
     */
    public static final String MONTH_CN = "月";
    /**
     * 中文-日
     */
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

    public static final String FIRST_DAY_OF_YEAR = "01-01";
    public static final String LAST_DAY_OF_YEAR = "12-31";
    public static final String FIRST_TIME_OF_DAY = " 00:00:00";
    public static final String LAST_TIME_OF_DAY = " 23:59:59";
    public static final String START_DATE = "startDate";
    public static final String END_DATE = "endDate";
    public static final String START_TIME = "startTime";
    public static final String END_TIME = "endTime";

    /**
     * 判断时间是不是今天
     *
     * @param date
     * @return 是返回true，不是返回false
     */
    public static boolean isNow(String date) {
        //当前时间
        Date now = new Date();
        SimpleDateFormat sf = new SimpleDateFormat("yyyy-MM-dd");
        //获取今天的日期
        String nowDay = sf.format(now);
        return date.equals(nowDay);
    }

    /**
     * 增加时间
     *
     * @param date
     * @param amountToAdd
     * @param unit        java.time.temporal.ChronoUnit
     * @return
     */
    public static Date plus(Date date, long amountToAdd, TemporalUnit unit) {
        Instant instant = date.toInstant();
        ZoneId zone = ZoneId.of("Asia/Shanghai");
        LocalDateTime newDate = LocalDateTime.ofInstant(instant, zone).plus(amountToAdd, unit);
        return Date.from(newDate.atZone(zone).toInstant());
    }

    /**
     * 将时间字符串按照默认格式DATE_FORMAT = "yyyy-MM-dd"，转换为Date
     *
     * @param dateStr
     * @return
     */
    public static Date parseStrToDate(String dateStr) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        return dateFormat.parse(dateStr, new ParsePosition(0));
    }
    
    /**
     * 将时间字符串按照默认格式DATE_FORMAT = "yyyy-MM-dd"，转换为Date
     *
     * @param dateStr
     * @return
     */
    public static Date parseMonthStrToDate(String dateStr) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM");
        return dateFormat.parse(dateStr, new ParsePosition(0));
    }

    /**
     * 将时间字符串按照默认格式DATE_FORMAT = "yyyy-MM-dd"，转换为Date
     *
     * @param dateStr
     * @return
     */
    public static Date parseStrToDateTime(String dateStr) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        return dateFormat.parse(dateStr, new ParsePosition(0));

    }

    /**
     * 将时间字符串按照默认格式DATE_FORMAT = "yyyy-MM"，转换为Date
     *
     * @param dateStr
     * @return
     */
    public static Date parseStrToMonthDate(String dateStr) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM");
        return dateFormat.parse(dateStr, new ParsePosition(0));
    }

    public static String parseDateToString(Date date, String fromat) {
        SimpleDateFormat dateFormat = new SimpleDateFormat(fromat);
        return dateFormat.format(date);
    }

    public static String parseLocalDateToString(LocalDate localDate) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        return localDate.format(fmt);
    }
    
    public static String parseLocalDateToStringByFormat(LocalDate localDate,String format) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern(format);
        return localDate.format(fmt);
    }

    public static String getMinLocalDateTime(LocalDate localDate) {
        LocalDateTime minTime = localDate.atTime(LocalTime.MIN);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return minTime.format(fmt);
    }

    public static String getMaxLocalDateTime(LocalDate localDate) {
        LocalDateTime mxnTime = localDate.atTime(LocalTime.MAX);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return mxnTime.format(fmt);
    }
    public static String get12HLocalDateTime(LocalDate localDate) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        String date= localDate.format(fmt)+" 12:00:00";
        return date;
    }
    public static String getMontMinLocalDateTime(LocalDate localDate) {
        LocalDateTime minTime = localDate.atTime(LocalTime.MIN);
        LocalDateTime firstDay = minTime.with(TemporalAdjusters.firstDayOfMonth());
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return firstDay.format(fmt);
    }

    public static long getDateDiff(Date date1,Date date2){
        long stateTimeLong = date1.getTime();
        long endTimeLong = date2.getTime();
        // 结束时间-开始时间 = 天数
        return Math.abs((endTimeLong-stateTimeLong)/(24*60*60*1000));
    }
    
    public static long getDateStringDiff(String date1,String date2,Integer dateType){
        Date dateGteDate = new Date();
        Date dateLteDate = new Date();
        if(dateType == NewPageParamsVO.DAY_TYPE){
            dateGteDate = DateUtils.parseStrToDate(date1);
            dateLteDate = DateUtils.parseStrToDate(date2);   
        }else if(dateType == NewPageParamsVO.MONTH_TYPE){
            dateGteDate = DateUtils.parseMonthStrToDate(date1);
            dateLteDate = DateUtils.parseMonthStrToDate(date2);
        }

       return getDateDiff(dateGteDate,dateLteDate);
    }
    public static String getDayLeter(String date){
        if (date == null){
            return null;
        }
        Calendar calendar   =   new GregorianCalendar();
        calendar.setTime(DateUtils.parseStrToDate(date));
        calendar.add(calendar.DATE,1);//把日期往后增加一天.整数往后推,负数往前移动
       String dateLetter  = parseDateToString( calendar.getTime(),"yyyy-MM-dd")  ;   //这个时间就是日期往后推一天的结果
        return  dateLetter;
    }

    public static String addDate(String Date) {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
        try {
            Date date = simpleDateFormat.parse(Date);
            Calendar calendar = new GregorianCalendar();
            calendar.setTime(date);
            calendar.add(calendar.DATE, 1);//把日期往后增加一天.整数往后推,负数往前移动
            date = calendar.getTime();   //这个时间就是日期往后推一天的结果
            return simpleDateFormat.format(date);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return null;
    }


    public static boolean checkDateCoincide(Date start1 , Date end1 ,Date start2 ,Date end2) {
        if ((!start1.after(end2)) && (!end1.before(start2))) {
            return true;
        }else {
            return false;
        }
    }

    public static void main(String[] args) {
      String date = getDayLeter("2021-11-10");
        System.out.println("===="+date);
    }

    /**
     * 根据年月获取当月的第一天和最后一天
     * @param date YYYY-MM格式
     * @return
     */
    public static Map<String, String> getMonthStardEndDate(String date) {
        String[] dateArr = date.split("-");
        int year = Integer.parseInt(dateArr[0]);
        int month = Integer.parseInt(dateArr[1]);
        LocalDate localDate = LocalDate.of(year, month, 1);
        LocalDate startDate = localDate.with(TemporalAdjusters.firstDayOfMonth());
        LocalDate endDate = localDate.with(TemporalAdjusters.lastDayOfMonth());
        Map<String, String> map = new HashMap<>();
        map.put("startDate", String.valueOf(startDate));
        map.put("endDate", String.valueOf(endDate));
        return map;
    }

    /**
     * 根据年获取当年的第一天和最后一天
     *
     * @param year YYYY
     * @return
     */
    public static Map<String, String> getYearStartEndDate(String year) {
        if (StringUtils.isBlank(year)) {
            throw new IllegalArgumentException("year string cant be null or ''");
        }
        Map<String, String> map = new HashMap<>();
        map.put("startDate", year + "-" + FIRST_DAY_OF_YEAR);
        map.put("endDate", year + "-" + LAST_DAY_OF_YEAR);
        return map;
    }
    /**
     * 根据年月获取当年的第一天和最后一天
     *
     * @param yearMonth YYYY-MM
     * @return
     */
    public static Map<String, String> getYearStartEndDateWithYearAndMonth(String yearMonth) {
        if (StringUtils.isBlank(yearMonth)) {
            throw new IllegalArgumentException("yearMonth string cant be null or ''");
        }
        String[] dateArr = yearMonth.split("-");
        return getYearStartEndDate(dateArr[0]);
    }

    /**
     * 根据yyyy-MM格式返回string类型的月初月末的日期
     * @param yearMonth
     * @return
     */
    public static Map<String, String> getMonthDate(String yearMonth) {
        Map<String, String> returnMap = new HashMap<>();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern(YEAR_MONTH_FORMAT);
        YearMonth ym = YearMonth.parse(yearMonth, fmt);
        LocalDate localDate = ym.atEndOfMonth();
        returnMap.put(START_DATE, localDate.with(TemporalAdjusters.firstDayOfMonth()).toString());
        returnMap.put(END_DATE, localDate.with(TemporalAdjusters.lastDayOfMonth()).toString());
        return returnMap;
    }

    /**
     * 判断是否是当月
     * @param yearMonth
     * @return
     */
    public static Boolean checkIsNowMonth(String yearMonth) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern(YEAR_MONTH_FORMAT);
        YearMonth ym = YearMonth.parse(yearMonth, fmt);
        LocalDate localDate = ym.atEndOfMonth();
        return LocalDate.now().getMonth().getValue() == localDate.getMonth().getValue();
    }

    /**
     * 月初的时间加上00:00:00
     * 月末的时间加上23:59:59
     * @param dateMap
     * @return
     */
    public static Map<String, String> dateFormatChange(Map<String, String> dateMap) {
        String startDate = dateMap.get(START_DATE);
        String endDate = dateMap.get(END_DATE);
        startDate = startDate + FIRST_TIME_OF_DAY;
        endDate = endDate + LAST_TIME_OF_DAY;
        Map<String, String> returnMap = new HashMap<>();
        returnMap.put(START_TIME, startDate);
        returnMap.put(END_TIME, endDate);
        return returnMap;
    }

}
