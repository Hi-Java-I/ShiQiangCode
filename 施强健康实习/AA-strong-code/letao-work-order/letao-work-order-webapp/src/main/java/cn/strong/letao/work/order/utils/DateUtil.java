package cn.strong.letao.work.order.utils;

import org.apache.commons.lang3.StringUtils;

import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;

/**
 * @author: dongzhengbei
 * @since: 2022.07.22 11:07
 */
public class DateUtil {
    private DateUtil() {}

    public static final String YMD_DASH = "yyyy-MM-dd";
    public static final String YMD_HSM="yyyy-MM-dd HH:mm:ss";

    //获取某个日期的开始时间
    public static Timestamp getDayStartTime(Date d) {
        Calendar calendar = Calendar.getInstance();
        if(null != d) {
            calendar.setTime(d);
        }
        calendar.set(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH),    calendar.get(Calendar.DAY_OF_MONTH), 0, 0, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return new Timestamp(calendar.getTimeInMillis());
    }

    //获取本周的开始时间
    public static Date getBeginDayOfWeek() {
        Date date = new Date();
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        int dayofweek = cal.get(Calendar.DAY_OF_WEEK);
        if (dayofweek == 1) {
            dayofweek += 7;
        }
        cal.add(Calendar.DATE, 2 - dayofweek);
        return getDayStartTime(cal.getTime());
    }

    //获取日期的月份开始时间
    public static Date getBeginDayOfMonthByDate(Date date){
        Calendar calendar = Calendar.getInstance();
        if(null != date) {calendar.setTime(date);}
        calendar.set(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), 1);
        return getDayStartTime(calendar.getTime());
    }

    /**
     * 当期日期加n个分钟
     */
    public static Date addMinutes(Integer minutes) {
        Calendar c = Calendar.getInstance();
        c.setTime(new Date());
        c.add(Calendar.MINUTE, minutes);
        return c.getTime();
    }

    /**
     * 当期日期加n个小时
     *
     * @param hours n小时
     * @return 时间
     */
    public static Date addHours(Integer hours) {
        Calendar c = Calendar.getInstance();
        c.setTime(new Date());
        c.add(Calendar.HOUR, hours);
        return c.getTime();
    }

    /**
     * @param hours n小时
     * @return 时间
     */
    public static Date addHours(Date date,Integer hours) {
        Calendar c = Calendar.getInstance();
        c.setTime(date);
        c.add(Calendar.HOUR, hours);
        return c.getTime();
    }

    /**
     * 时间增加月份
     * @param month 月份数
     * @return 时间
     */
    public static Date addMonth(Date date,Integer month) {
        Calendar c = Calendar.getInstance();
        c.setTime(date);
        c.add(Calendar.MONTH, month);
        return c.getTime();
    }

    /**
     * 增加n天日期
     *
     * @param days 天
     * @return 时间
     */
    public static Date addDays(Date date,Integer days) {
        Calendar c = Calendar.getInstance();
        c.setTime(date);
        c.add(Calendar.DATE, days);
        return c.getTime();
    }

    /**
     * 获取昨天的日期 yyyy-MM_dd
     */
    public static String yesterdayString(){
        Calendar c = Calendar.getInstance();
        c.setTime(new Date());
        c.add(Calendar.DATE,-1);
        c.getTime();
        return dateToStr(c.getTime(),YMD_DASH);
    }

    /**
     * 获取昨天的开始时间
     */
    public static Date yesterdayStartTime(){
        Calendar c = Calendar.getInstance();
        c.setTime(new Date());
        c.add(Calendar.DATE,-1);
        c.set(Calendar.HOUR_OF_DAY,0);
        c.set(Calendar.MINUTE,0);
        c.set(Calendar.SECOND,0);
        return c.getTime();
    }

    /**
     * 获取明天的开始时间
     */
    public static Date tomorrowStartTime(){
        Calendar c = Calendar.getInstance();
        c.setTime(new Date());
        c.add(Calendar.DATE,1);
        c.set(Calendar.HOUR_OF_DAY,0);
        c.set(Calendar.MINUTE,0);
        c.set(Calendar.SECOND,0);
        return c.getTime();
    }

    /**
     * 获取这个分钟最大值
     */
    public static Date maxSecondsOfMinutes(Date date){
        Calendar c = Calendar.getInstance();
        c.setTime(date);
        c.set(Calendar.SECOND,59);
        c.set(Calendar.MILLISECOND, 999);
        return c.getTime();
    }

    /**
     * 获取这个分钟最小值
     */
    public static Date minSecondsOfMinutes(Date date){
        Calendar c = Calendar.getInstance();
        c.setTime(date);
        c.set(Calendar.SECOND,0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTime();
    }

    /**
     * 获取明天的开始时间
     */
    public static LocalDateTime tomorrowLocalDateStartTime(){
        Calendar c = Calendar.getInstance();
        c.setTime(new Date());
        c.add(Calendar.DATE,1);
        c.set(Calendar.HOUR_OF_DAY,0);
        c.set(Calendar.MINUTE,0);
        c.set(Calendar.SECOND,0);
        return dateToLocalDateTime(c.getTime());
    }


    /**
     * 获取昨天的结束时间
     */
    public static Date yesterdayEndTime(){
        Calendar c = Calendar.getInstance();
        c.setTime(new Date());
        c.add(Calendar.DATE,-1);
        c.set(Calendar.HOUR_OF_DAY,23);
        c.set(Calendar.MINUTE,59);
        c.set(Calendar.SECOND,59);
        return c.getTime();
    }


    /**
     * Date转换为字符串
     * @param date       - 时间
     * @param formatType - 该字符串格式
     **/
    public static String dateToStr(Date date, String formatType) {
        if (date == null){
            return "";
        }
        if (StringUtils.isBlank(formatType)){
            formatType = YMD_DASH;
        }
        DateFormat sdf = new SimpleDateFormat(formatType);
        return sdf.format(date);
    }

    /**
     * 将 Date 转为 LocalDateTime
     *
     * @param date 日期
     * @return java.time.LocalDateTime;
     */
    public static LocalDateTime dateToLocalDateTime(Date date) {
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
    }

    /**
     * 计算两个日期相差多少秒
     */
    public static long diffSecond(Date d1,Date d2){
        return d1.getTime()/1000-d2.getTime()/1000;
    }

    /**
     * 获取1970-01-01 00:00:00 的值
     */
    public static Date startDate(){
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_YEAR,1970);
        c.add(Calendar.DAY_OF_MONTH,1);
        c.set(Calendar.HOUR_OF_DAY,1);
        c.set(Calendar.HOUR,0);
        c.set(Calendar.MINUTE,0);
        c.set(Calendar.SECOND,0);
        return c.getTime();
    }
    /**
     * 判断时间是否是默认时间
     */
    public static Boolean defaultTime(LocalDateTime time){
        if(time==null){
            return false;
        }
        LocalDateTime dateTime1 = LocalDateTime.of(1970, 1, 1, 00, 00, 00);
        return dateTime1.equals(time);
    }

    public static String getBeforeDate(LocalDateTime now, Integer minute) {
        // 获取当前时间前多少分钟，前半小时 前1小时
        LocalDateTime halfMinuteBefore = now.minusMinutes(minute);
        // 格式化为字符串
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return halfMinuteBefore.format(formatter);
    }
}
