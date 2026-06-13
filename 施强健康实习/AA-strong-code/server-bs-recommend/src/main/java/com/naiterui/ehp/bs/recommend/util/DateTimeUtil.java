package com.naiterui.ehp.bs.recommend.util;

import cn.hutool.core.date.LocalDateTimeUtil;
import org.apache.commons.lang3.tuple.Pair;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.Calendar;
import java.util.Date;

public class DateTimeUtil {

    /**
     * 日期格式:yyyy-MM-dd HH:mm:ss
     */
    public static final String DATE_FORMAT = "yyyy-MM-dd HH:mm:ss";

    public static final String DATE_FORMAT_DAY = "yyyy-MM-dd";

    public static String getDateTimeStr(Date date){
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd HH:mm");
        return sdf.format(date);
    }

    public static Date getStartTime() {
        Calendar todayStart = Calendar.getInstance();
        todayStart.set(Calendar.HOUR_OF_DAY, 0);
        todayStart.set(Calendar.MINUTE, 0);
        todayStart.set(Calendar.SECOND, 0);
        todayStart.set(Calendar.MILLISECOND, 0);
        return todayStart.getTime();
    }


    public static Date setTime(Date date, Integer hour, Integer minute) {
        Calendar instance = Calendar.getInstance();
        instance.setTime(date);
        instance.set(Calendar.HOUR_OF_DAY, hour);
        instance.set(Calendar.MINUTE, minute);
        instance.set(Calendar.SECOND, 0);
        instance.set(Calendar.MILLISECOND, 0);
        return instance.getTime();
    }


    public static String getThisYearMonth(){
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM");
        Date date = new Date();
        return format.format(date);
    }

    /**
     * 时间类型转换
     * Date转Str
     * @param date
     * @return
     */
    public static String dateFormatter(Date date) {
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern(DATE_FORMAT);
        LocalDateTime localDateTime = LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
        return dateTimeFormatter.format(localDateTime);
    }

    /**
     * 比较两个日期是否在同一天
     * @param date1
     * @param date2
     * @return
     */
    public static boolean isSameDay(Date date1, Date date2) {
        LocalDate localDate1 = date1.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate localDate2 = date2.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        return localDate1.isEqual(localDate2);
    }

    /**
     * String类型转LocalDate
     * @param dateStr
     * @return
     */
    public static LocalDate strConvertToLocalDate(String dateStr) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DATE_FORMAT_DAY);
        return LocalDate.parse(dateStr, formatter);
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

    public static String dateTimeConvertToStr(Date date){
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT);
        return sdf.format(date);
    }

    public static String dateConvertToStr(Date date){
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT_DAY);
        return sdf.format(date);
    }


    /**
     * 根据传入时间获取其当天最大值
     * @param date
     * @return
     */
    public static Date getEndOfDay(Date date) {
        LocalDate localDate = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDateTime endOfDay = localDate.atTime(23, 59, 59); // 设置时间为23:59:59
        return Date.from(endOfDay.atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * 1-今日，2-昨日，3-本周，4-上周，5-本月，6-上月
     *
     * @param type
     * @return
     */
    public static Pair<LocalDateTime, LocalDateTime> getDateTimeScope(Integer type) {
        LocalDateTime startTime = null;
        LocalDateTime endTime = null;
        switch (type) {
            case 1:
                startTime = LocalDateTimeUtil.beginOfDay(LocalDateTime.now());
                endTime = LocalDateTimeUtil.endOfDay(LocalDateTime.now());
                break;
            case 2:
                startTime = LocalDateTimeUtil.beginOfDay(LocalDateTime.now().minusDays(1));
                endTime = LocalDateTimeUtil.endOfDay(LocalDateTime.now().minusDays(1));
                break;
            case 3:
                startTime = LocalDateTimeUtil.beginOfDay(LocalDateTime.now().with(DayOfWeek.MONDAY));
                endTime = LocalDateTimeUtil.endOfDay(LocalDateTime.now().with(DayOfWeek.SUNDAY));
                break;
            case 4:
                startTime = LocalDateTimeUtil.beginOfDay(LocalDateTime.now().minusWeeks(1).with(DayOfWeek.MONDAY));
                endTime = LocalDateTimeUtil.endOfDay(LocalDateTime.now().minusWeeks(1).with(DayOfWeek.SUNDAY));
                break;
            case 5:
                startTime = LocalDateTimeUtil.beginOfDay(LocalDateTime.now().with(TemporalAdjusters.firstDayOfMonth()));
                endTime = LocalDateTimeUtil.endOfDay(LocalDateTime.now().with(TemporalAdjusters.lastDayOfMonth()));
                break;
            case 6:
                startTime = LocalDateTimeUtil.beginOfDay(LocalDateTime.now().minusMonths(1).with(TemporalAdjusters.firstDayOfMonth()));
                endTime = LocalDateTimeUtil.endOfDay(LocalDateTime.now().minusMonths(1).with(TemporalAdjusters.lastDayOfMonth()));
                break;
            default:
                break;
        }
        return Pair.of(startTime, endTime);
    }

}
