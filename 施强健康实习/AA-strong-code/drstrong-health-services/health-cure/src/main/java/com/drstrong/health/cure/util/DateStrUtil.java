package com.drstrong.health.cure.util;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import org.apache.commons.lang3.tuple.MutablePair;
import org.apache.commons.lang3.tuple.Pair;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

/**
 * @author liping
 * @since 2022/7/7
 */
public class DateStrUtil {

    public static final int MINITE_ZERO = 0;

    public static final int MINITE_THIRTY = 30;

    public static final int HOUR_EIGHT = 8;

    public static final int HOUR_TWELVE = 12;

    public static final int HOUR_FOURTEEN = 14;

    public static final int HOUR_SIXTEEN = 16;

    public static final int HOUR_SEVENTEEN = 17;

    private static final String[] WEEK = new String[]{"周日", "周一", "周二", "周三", "周四","周五","周六"};

    private static final String[] WEEK_BRACKETS = new String[]{"(周日)", "(周一)", "(周二)", "(周三)", "(周四)", "(周五)", "(周六)"};

    public static final int DECADE_LIMIT = 10;

    public static final int MIN_TO_HOUR_LIMIT = 60;

    /**
     * 日期格式:yyyy-MM-dd HH:mm:ss
     */
    public static final String DATE_FORMAT = "yyyy-MM-dd HH:mm:ss";

    public static final String DAY_TIME_FORMAT = "yyyyMMdd";

    public static final String DAY_FORMAT = "yyyy-MM-dd";

    public static final String HOUR_MINUTE_FORMAT = "HH:mm";

    public static String dateDeal(Date date) {
        DateTime dateTime = new DateTime(date);
        int hour = DateUtil.hour(dateTime, true);
        String str = DateUtil.format(dateTime, "yyyy年M月d日 ");
        //去除年份显示
        str = str.substring(5);
        str += WEEK_BRACKETS[DateUtil.dayOfWeek(dateTime) - 1] + " ";
        switch (hour) {
            case HOUR_EIGHT:
                str += "上午";
                break;
            case HOUR_FOURTEEN:
                str += "下午";
                break;
            default:
                break;
        }
        return str;
    }

    public static LocalDateTime timeStamptToLocalDateTime(long timeStamp){
        return Instant.ofEpochMilli(timeStamp).atZone(ZoneId.systemDefault()).toLocalDateTime();
    }

    public static String cardDateFormat(Date date) {
        DateTime dateTime = new DateTime(date);
        int hour = DateUtil.hour(dateTime, true);
        String str = DateUtil.format(dateTime, "yyyy年M月d日");
        str += WEEK_BRACKETS[DateUtil.dayOfWeek(dateTime) - 1];
        if (hour < 12) {
            str += "上午";
        } else if (hour < 18) {
            str += "下午";
        } else {
            str += "晚上";
        }
        return str;
    }

    public static String cardDateLogFormat(Date date) {
        DateTime dateTime = new DateTime(date);
        int hour = DateUtil.hour(dateTime, true);
        String str = DateUtil.format(dateTime, "yyyy年M月d日 ");
        str += WEEK[DateUtil.dayOfWeek(dateTime) - 1] + " ";
        if (hour < 12) {
            str += "上午";
        } else if (hour < 18) {
            str += "下午";
        } else {
            str += "晚上";
        }
        return str;
    }


    public static String cancelFormat(Date date) {
        DateTime dateTime = new DateTime(date);
        int hour = DateUtil.hour(dateTime, true);
        String str = DateUtil.format(dateTime, "M月d日");
        if (hour < 12) {
            str += "上午";
        } else if (hour < 18) {
            str += "下午";
        } else {
            str += "晚上";
        }
        return str;
    }

    public static void main(String[] args) {
        System.out.println(cardDateFormat(DateUtil.date()));
    }

    public static String dateDealAndYear(Date date) {
        DateTime dateTime = new DateTime(date);
        int hour = DateUtil.hour(dateTime, true);
        String str = DateUtil.format(dateTime, "yyyy年MM月dd日 ");
        str += WEEK[DateUtil.dayOfWeek(dateTime) - 1] + " ";
        switch (hour) {
            case HOUR_EIGHT:
                str += "上午";
                break;
            case HOUR_FOURTEEN:
                str += "下午";
                break;
            default:
                break;
        }
        return str;
    }

    public static Integer transDateDetail(Date date) {
        DateTime dateTime = new DateTime(date);
        int hour = DateUtil.hour(dateTime, true);
        switch (hour) {
            case HOUR_EIGHT:
                return 1;
            case HOUR_FOURTEEN:
                return 2;
            default:
                break;
        }
        return 0;
    }

    public static String dateWeekConversion(DateTime reserveDate) {
        int hour = DateUtil.hour(reserveDate, true);
        String str = DateUtil.format(reserveDate, "yyyy年MM月dd日 ");
        str+= WEEK[DateUtil.dayOfWeek(reserveDate)-1]+" ";
        switch (hour) {
            case HOUR_EIGHT:
                str += "上午";
                break;
            case HOUR_FOURTEEN:
                str += "下午";
                break;
            case 22:
                str += "晚上";
                break;
            default:
                break;
        }
        return str;
    }

    public static String minChangeFormat(Long time) {
        int h = Math.toIntExact(time / MIN_TO_HOUR_LIMIT);
        int min = Math.toIntExact(time % MIN_TO_HOUR_LIMIT);
        String m;
        if (min > DECADE_LIMIT) {
            m = String.valueOf(min);
        } else {
            m = "0" + min;
        }
        String returnTime;
        if (time / MIN_TO_HOUR_LIMIT > 0) {
            if (h < DECADE_LIMIT) {
                returnTime = "0" + h + ":" + m;
            } else {
                returnTime = h + ":" + m;
            }
        }else{
            returnTime = "00:" + m;
        }
        return returnTime;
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
     * 时间类型转换
     * Date转Str
     * @param date
     * @return
     */
    public static String dateFormatter(Date date, String dateFormat) {
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern(dateFormat);
        LocalDateTime localDateTime = LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
        return dateTimeFormatter.format(localDateTime);
    }

    public static String dateConversion(Date reserveDate) {
        int hour = DateUtil.hour(reserveDate, true);
        String str = DateUtil.format(reserveDate, "yyyy年MM月dd日 ");
        switch (hour) {
            case 8:
                str += "上午";
                break;
            case 13:
                str += "下午";
                break;
            case 14:
                str += "下午";
                break;
            case 22:
                str += "晚上";
                break;
            default:
                break;
        }
        return str;
    }

    public static boolean isToday(Date date) {
        SimpleDateFormat fmt = new SimpleDateFormat(DAY_TIME_FORMAT);
        String today = fmt.format(new Date());
        String target = fmt.format(date);
        return Objects.equals(today, target);
    }

    /**
     * 判断传入时间与当前时间是否大于等于7
     * @param givenDate
     * @return
     */
    public static boolean isMoreThanOrSevenDaysAgo(Date givenDate) {
        LocalDateTime givenDateTime = givenDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
        // 获取当前的 LocalDateTime
        LocalDateTime currentDateTime = LocalDateTime.now();
        // 仅保留年月日部分
        LocalDate inputDate = givenDateTime.toLocalDate();
        LocalDate currentDate = currentDateTime.toLocalDate();
        // 计算两个日期之间的天数差
        return ChronoUnit.DAYS.between(currentDate, inputDate) >= 7;

    }

    public static Date maxCurrentDay(){
        // 获取当前日期
        LocalDate today = LocalDate.now();
        // 设置当天的最大时间
        LocalDateTime maxDateTime = today.atTime(LocalTime.MAX);
        // 转换为 Date 对象
        return Date.from(maxDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * 根据日期字符获取周几
     * @param dateString yyyy-MM-dd
     * @return
     */
    public static String getWeek(String dateString) {
        // 定义日期格式
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        // 解析字符串为 Date 对象
        Date date = null;
        try {
            date = sdf.parse(dateString);
        } catch (ParseException e) {
        }
        // 使用 Calendar 获取星期几
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        // 获取星期几，1=星期天, 2=星期一, ..., 7=星期六
        int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK);
        // 将星期几转换为文字
        String[] weekDays = {"", "周天", "周一", "周二", "周三", "周四", "周五", "周六"};
        return weekDays[dayOfWeek];
    }

    /**
     * 获取当前到未来几天的所有日期，yyyy-MM-dd
     * @param range
     * @return
     */
    public static List<String> getRangeDateStr(LocalDate currentDate,Integer range) {
        // 创建一个DateTimeFormatter来格式化日期为yyyy-MM-dd
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        // 生成当前日期到当前日期 + 14天的日期列表
        List<String> dateRange = new ArrayList<>();
        for (int i = 0; i <= range; i++) {
            // 计算每个日期
            LocalDate date = currentDate.plusDays(i);
            // 格式化并添加到列表
            dateRange.add(date.format(formatter));
        }
        return dateRange;
    }

    /**
     * 根据传入时间和位格式 返回对应位的值
     * @param date
     * @param patter
     * @return
     */
    public static String getDatePosition(Date date , String patter) {
        // 创建 SimpleDateFormat 对象，提取小时（两位）
        SimpleDateFormat hourFormat = new SimpleDateFormat(patter);
        // 获取小时并打印
        return hourFormat.format(date);
    }

    /**
     * 获取当天时间，时分秒为0
     * @return
     */
    public static Date getCurrentDay(Integer plusDay) {
        // 获取当前日期
        LocalDate localDate = LocalDate.now();
        if (Objects.nonNull(plusDay)) {
            localDate = localDate.plusDays(plusDay);
        }
        // 将 LocalDate 转换为 LocalDateTime，并设置为 00:00:00
        LocalDateTime startOfDay = localDate.atStartOfDay();
        // 将 LocalDateTime 转换为 Date 类型
        return Date.from(startOfDay.atZone(ZoneId.systemDefault()).toInstant());
    }


    public static String formatWithoutAmPm(Date date) {
        if (date == null) {
            return "";
        }
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return sdf.format(date);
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
