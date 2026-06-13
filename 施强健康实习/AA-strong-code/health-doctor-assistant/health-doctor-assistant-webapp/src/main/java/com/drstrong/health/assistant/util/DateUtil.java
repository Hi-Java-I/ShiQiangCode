package com.drstrong.health.assistant.util;

import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.constant.DaWarningTipConstant;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.apache.logging.log4j.util.Strings;

import java.sql.Timestamp;
import java.text.ParseException;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.Date;
import java.util.Objects;

public class DateUtil {

    public static String DEFAULT_DATE_STR = "2000-01-01 00:00:00";

    /**
     * 日期格式:yyyy-MM-dd HH:mm:ss
     */
    public static final String DATE_FORMAT_STR = "yyyy-MM-dd HH:mm:ss";
    public static final String DATE_STR = "yyyy-MM-dd";
    public static final String TIME_STR = "HH:mm:ss";

    /**
     * 日期格式:yyyy-MM-dd HH:mm
     */
    public static final String DATE_FORMAT_SEVENTEEN = "yyyy.MM.dd HH:mm";

    public static final String DOCTOR_INTENTION_DEFAULT_DATE_TIME = "2000-01-01 00:00:00";

    private static final int ONE_DAY_HOUR = 24;

    private static final int ONE_HOUR_MINITE = 60;

    public static Date parseDate(String time){
        if(StringUtils.isBlank(time)){
            return null;
        }
        try {
            return DateUtils.parseDate(time, "yyyy-MM-dd HH:mm:ss");
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static String formatDate(Date time){
        if(time == null){
            return Strings.EMPTY;
        }
        return DateFormatUtils.format(time,"yyyy-MM-dd HH:mm:ss");
    }

    public static String checkIsDefaultDate(String time){
        if(time == null || Objects.equals(time, DEFAULT_DATE_STR)){
            return Strings.EMPTY;
        } else {
            return time;
        }
    }

    /**
     * 时间类型转换
     * Str转LocalDateTime
     * @param dateStr
     * @return
     */
    public static LocalDateTime dateFormatter(String dateStr) {
        if (StrUtil.isEmpty(dateStr)){
            return null;
        }
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern(DATE_FORMAT_STR);
        return LocalDateTime.parse(dateStr, dateTimeFormatter);
    }

    /**
     * 时间类型转换
     * Date转LocalDateTime
     * @param date
     * @return
     */
    public static LocalDateTime dateFormatterToLocalDateTime(Date date) {
        Instant instant = date.toInstant();
        return instant.atZone(ZoneId.systemDefault()).toLocalDateTime();
    }

    /**
     * 时间类型转换
     * LocalDateTime转Date
     * @param localDateTime
     * @return
     */
    public static Date localDateTimeFormatterToDate(LocalDateTime localDateTime) {
        ZonedDateTime zonedDateTime = localDateTime.atZone(ZoneId.systemDefault());
        return Date.from(zonedDateTime.toInstant());
    }

    /**
     * 根据时间戳获取LocalDateTime
     * @param timestamp
     * @return
     */
    public static LocalDateTime getLocalDateTimeByTimestamp(Long timestamp) {
        Instant instant = Instant.ofEpochMilli(timestamp);
        return LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
    }

    /**
     * 根据LocalDateTime获取时间戳(秒级)
     * @param localDateTime
     * @return
     */
    public static Long getTimestampByLocalDateTime(LocalDateTime localDateTime) {
        return localDateTime.toEpochSecond(ZoneOffset.UTC);
    }

    /**
     * 比较两个时间误差是否在1秒内
     * @param firstLocalDateTime
     * @param secondLocalDateTime
     * @return
     */
    public static Boolean compareLocalDateTimeWithinSeconds(LocalDateTime firstLocalDateTime, LocalDateTime secondLocalDateTime) {
        long seconds = ChronoUnit.SECONDS.between(firstLocalDateTime, secondLocalDateTime);
        return Math.abs(seconds) <= 1;
    }

    /**
     * 获得某天最大时间
     * @param date
     * @return
     */
    public static Date getStartOrEndDateOfDay(Date date, boolean isStart) {
        LocalDateTime localDateTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(date.getTime()), ZoneId.systemDefault());
        LocalDateTime endOfDay = localDateTime.with(isStart ? LocalTime.MIN : LocalTime.MAX).withNano(0);
        return Date.from(endOfDay.atZone(ZoneId.systemDefault()).toInstant());
    }

    public static String workOrderCreateTimeConvert(LocalDateTime dateTime) {
        LocalDateTime now = LocalDateTime.now();
        long difference = Duration.between(dateTime, now).toMinutes();
        return difference / ONE_DAY_HOUR / ONE_HOUR_MINITE + "天"
                + difference / ONE_HOUR_MINITE % ONE_DAY_HOUR + "小时"
                + difference % ONE_HOUR_MINITE + "分";
    }

    public static String workOrderTimeOutTimeConvert(LocalDateTime dateTime) {
        LocalDateTime now = LocalDateTime.now();
        long difference = Duration.between(dateTime, now).toMinutes();
        if (difference >= 0) {
            return "已经过期" + difference / ONE_DAY_HOUR / ONE_HOUR_MINITE + "天"
                    + difference / ONE_HOUR_MINITE % ONE_DAY_HOUR + "小时"
                    + difference % ONE_HOUR_MINITE + "分";
        } else {
            difference = -difference;
            return difference / ONE_DAY_HOUR / ONE_HOUR_MINITE + "天"
                    + difference / ONE_HOUR_MINITE % ONE_DAY_HOUR + "小时"
                    + difference % ONE_HOUR_MINITE + "分后过期";
        }
    }

    public static String workOrderEndTimeConvert(LocalDateTime dateTime) {
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern(DATE_FORMAT_SEVENTEEN);
        return dateTime.format(dateTimeFormatter);
    }

    public static Long getSecondsUntilNextDayStart() {
        LocalDate currentDate = LocalDate.now();
        LocalDate nextDay = currentDate.plusDays(1);
        LocalDate nextDayStart = nextDay.atStartOfDay().toLocalDate();
        LocalDateTime currentDateTime = LocalDateTime.now();
        LocalDateTime nextDayStartDateTime = nextDayStart.atStartOfDay();
        return ChronoUnit.SECONDS.between(currentDateTime, nextDayStartDateTime);
    }

    /**
     * 获取上下午标识
     * 1-上午，2-下午
     */
    public static Integer getNoonFlag() {
        LocalDateTime now = LocalDateTime.now();
        return now.toLocalTime().isAfter(LocalTime.of(0, 0)) && now.toLocalTime().isBefore(LocalTime.of(12, 0)) ?
                DaWarningTipConstant.MORNING_FLAG :
                now.toLocalTime().isAfter(LocalTime.of(12, 0)) && now.toLocalTime().isBefore(LocalTime.of(23, 59)) ?
                        DaWarningTipConstant.AFTERNOON_FLAG :
                        null;
    }

    public static String getDateTimeByNoonFlag(Integer noonFlag) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime dateTime;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DATE_FORMAT_STR);
        if (noonFlag == DaWarningTipConstant.MORNING_FLAG) {
            dateTime = LocalDateTime.of(now.toLocalDate(), LocalTime.of(11, 0));
        } else {
            dateTime = LocalDateTime.of(now.toLocalDate(), LocalTime.of(16, 0));
        }
        return dateTime.format(formatter);
    }

    public static long getSecondsUntilMidnight() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime midnight = LocalDateTime.of(now.toLocalDate().plusDays(1), LocalTime.MIDNIGHT);
        Duration duration = Duration.between(now, midnight);
        return duration.getSeconds();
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

    // 获取当月的第一天
    public static LocalDate getFirstDayOfMonthByTimestamp(Long timestamp) {
        LocalDate localDate;
        if (timestamp == null) {
            localDate = LocalDate.now().with(TemporalAdjusters.firstDayOfMonth());
        } else {
            ZonedDateTime zonedDateTime = ZonedDateTime.ofInstant(Instant.ofEpochMilli(timestamp), ZoneId.systemDefault());
            localDate = YearMonth.from(zonedDateTime).atDay(1);
        }
        return localDate;
    }

    public static Long localDateTimeConvertToTimestamp(LocalDateTime localDateTime) {
        // 将LocalDateTime转换为ZonedDateTime，这里使用系统默认时区
        ZonedDateTime zonedDateTime = localDateTime.atZone(ZoneId.systemDefault());
        // 将ZonedDateTime转换为Instant
        Instant instant = zonedDateTime.toInstant();
        // 将Instant转换为long类型的时间戳
        return instant.toEpochMilli();
    }

    public static String localDateConvertToStr(LocalDate localDate) {
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern(DATE_STR);
        return localDate.format(dateTimeFormatter);
    }

    public static String localTimeConvertToStr(LocalTime localTime) {
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern(TIME_STR);
        return localTime.format(dateTimeFormatter);
    }

    public static String localDateTimeConverToString(LocalDateTime localDateTime,String format){
        // 创建一个DateTimeFormatter对象，用于定义日期时间的格式
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);
        return localDateTime.format(formatter);
    }

    public static Long getTimeRemainingTodayInSeconds() {
        // 获取当前的本地日期时间
        LocalDateTime now = LocalDateTime.now();
        // 定义一天的结束时间为 23:59:59
        LocalDateTime endOfDay = LocalDateTime.of(now.toLocalDate(), LocalDateTime.MAX.toLocalTime());
        // 计算剩余时间
        Duration remainingTime = Duration.between(now, endOfDay);

        // 获取剩余的秒数
        return remainingTime.getSeconds();
    }

    public static Long convertTimeStamp(LocalDateTime localDateTime) {
        return localDateTime.toInstant(ZoneOffset.of("+8")).toEpochMilli();

    }

    public static LocalDateTime convertTimeStamp(Long timeStamp) {
        return LocalDateTime.ofInstant(java.time.Instant.ofEpochMilli(timeStamp), ZoneId.of("+8"));
    }

    public static Date getTimeFromPlusAndHour(LocalDateTime localDateTime, Integer days, Integer hours, Integer minutes, Integer seconds) {
        // 获取当前时间
        if (Objects.isNull(localDateTime)){
            localDateTime = LocalDateTime.now();
        }


        // 加 14 天并设置为当天早上 8 点
        LocalDateTime dateTime = localDateTime.plusDays(days).withHour(hours).withMinute(minutes).withSecond(seconds).withNano(0);

        // 转为 java.util.Date
        return Date.from(dateTime.atZone(ZoneId.systemDefault()).toInstant());
    }
}
