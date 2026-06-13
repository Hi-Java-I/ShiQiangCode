package com.naiterui.ehp.bs.doctor.utils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;


/**
 * @author Administrator
 */
public class DateTimeFormatUtil {

    private DateTimeFormatUtil() {
    }

    public static final String DATE_START_SUFFIX=" 00:00:00";
    public static final String DATE_END_SUFFIX=" 23:59:59";


    public static final String SECOND_DATE_SUFFIX=":00";

    public static final String HH_MM = "HH:mm";
    public static final String HH_MM_SS = "HH:mm:ss";
    public static final String YYYY_MM_DD = "yyyy-MM-dd";
    public static final String MM = "MM";
    public static final String YYYY_MM = "yyyy-MM";
    public static final String YYYYMMDD = "yyyyMMdd";
    public static final String YYYY_MM_DD_HH_MM_SS = "yyyy-MM-dd HH:mm:ss";
    public static final String YYYY_MM_DD_HH_MM = "yyyy-MM-dd HH:mm";
    public static final String YYYY_MM_DD_HH_MM_DASH = "yyyy-MM-dd_HH:mm";
    public static final String YYYYMMDDHHMMSS = "yyyyMMddHHmmss";
    public static final String YYYY_MM_DD_HH = "yyyy-MM-dd HH";
    public static final String YYYY = "yyyy";

    /**
     * 数据库默认时间时间格式
     */
    public static final String DEFAULT_DATE_FORMAT="1900-01-01";
    public static final String DEFAULT_DATETIME_FORMAT="1900-01-01 00:00:00";

    /**
     * 获取默认的时间格式
     * @return LocalDateTime
     */
    public static LocalDateTime getDefaultDatetime(){
        DateTimeFormatter dtf= DateTimeFormatter.ofPattern(YYYY_MM_DD_HH_MM_SS);
        return LocalDateTime.parse(DEFAULT_DATETIME_FORMAT, dtf);
    }

    /**
     * 查询日期格式
     * @param localDate
     * @return
     */
    public static String getLocalDateString(LocalDate localDate, String format){
        //定义时间格式
        DateTimeFormatter dtf= DateTimeFormatter.ofPattern(format);
        //转换成String类型
        return localDate.format(dtf);
    }

    /**
     * 获取字符串
     * @param localDate
     * @param format
     * @return String
     */
    public static String getLocalDateTimeString(LocalDateTime localDate, String format){

        DateTimeFormatter dtf= DateTimeFormatter.ofPattern(format);
        //转换成String类型
        return localDate.format(dtf);
    }

    /**
     * 获取字符串
     *
     * @param format
     * @return String
     */
    public static String getLocalTimeString(LocalTime localTime, String format) {

        DateTimeFormatter dtf = DateTimeFormatter.ofPattern(format);
        //转换成String类型
        return localTime.format(dtf);
    }

    /**
     * 获取字符串
     *
     * @param localDate
     * @return String
     */
    public static String getLocalDateString(LocalDate localDate) {
         LocalDateTime localDateTime = localDate.atStartOfDay();
         DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern(YYYY_MM_DD_HH_MM_SS);
         return localDateTime.format(dateTimeFormatter);
    }

    /**
     * 将日期转成相应的时间格式
     * @param date
     * @param format
     * @return LocalDate
     */
    public static LocalDate getLocalDate(String date, String format){
        //定义时间格式
        DateTimeFormatter dtf= DateTimeFormatter.ofPattern(format);
        return LocalDate.parse(date, dtf);
    }

    /**
     * 将日期转成相应的时间格式
     *
     * @param date
     * @param format
     * @return LocalDate
     */
    public static LocalTime getLocalTime(String date, String format) {
        //定义时间格式
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern(format);
        return LocalTime.parse(date, dtf);
    }

    /**
     * 获取时间格式
     * @param dateTime
     * @param format
     * @return LocalDateTime
     */
    public static LocalDateTime getLocalDateTime(String dateTime, String format){
        DateTimeFormatter dtf= DateTimeFormatter.ofPattern(format);
        return LocalDateTime.parse(dateTime, dtf);
    }

    /**
     * 检查时间格式是否为数据库默认格式
     * @param localDateTime 验证的时间
     * @return boolean 是否为默认的时间格式
     */
    public static boolean checkNonDefaultDateFormat(LocalDateTime localDateTime){
        String strDate=getLocalDateTimeString(localDateTime, YYYY_MM_DD);
        if(!DEFAULT_DATE_FORMAT.equals(strDate)){
            return true;
        }
        return false;
    }

    /**
     * 检查时间格式是否为数据库默认格式
     * @param localDate 验证的时间
     * @return boolean 是否为默认的时间格式
     */
    public static boolean checkNonDefaultDateFormat(LocalDate localDate){
        String strDate=getLocalDateString(localDate, YYYY_MM_DD);
        if(!DEFAULT_DATE_FORMAT.equals(strDate)){
            return true;
        }
        return false;
    }

    /**
     * 字符串yyyy-MM-dd HH:mm 转换成 yyyy-MM-dd HH:mm:ss
     * @return
     */
    public static String convertToStr(String originalDateString){
        DateTimeFormatter originalFormatter = DateTimeFormatter.ofPattern(YYYY_MM_DD_HH_MM);

        // 解析原始日期字符串为LocalDateTime
        LocalDateTime dateTime = LocalDateTime.parse(originalDateString, originalFormatter);

        // 定义目标日期字符串的格式（包含秒）
        DateTimeFormatter targetFormatter = DateTimeFormatter.ofPattern(YYYY_MM_DD_HH_MM_SS);

        // 由于LocalDateTime的秒部分默认为0，我们只需要使用目标格式进行格式化即可
        return dateTime.format(targetFormatter);
    }
}
