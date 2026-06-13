package com.drstrong.health.cure.util;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.cure.constants.BusinessConstant;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * @author liping
 * @since 2022/7/5
 */
public class CureDateUtils {

    public static final String DATE_FORMAT = "yyyy-MM";

    public static final String DATE_DAY_FORMAT = "yyyy-MM-dd";

    public static final String DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";

    public static final String TIME_FORMAT = "HH:mm:ss";
    /**
     * 解决sonar问题
     * add a private constructor to hide the implicit public one
     */
    private CureDateUtils(){}

    public static final int TWO_WEEK_DAYS = 14;

    /**
     * 根据yyyy-MM格式的日期获取当月第一天和最后一天
     * @param dateStr
     * @return
     */
    public static Map<String, String> getYearMonthFirstAndEndDay(final String dateStr) {
        Map<String, String> map = new HashMap<>();
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern(DATE_FORMAT);
        YearMonth ym = YearMonth.parse(dateStr, dtf);
        LocalDate ld = ym.atEndOfMonth();
        map.put("start", dateStr + "-01 00:00:00");
        map.put("end", ld + " 23:59:59");
        return map;
    }

    /**
     *
     * @param queryType   1-医生端
     * @param consultationTime
     * @return
     */
    public static List<Date> getAvailableDates(Integer queryType, String consultationTime) {
        //根据就诊时间判断是否出诊
        LocalDateTime localDateTime = LocalDateTime.now();
        JSONObject jsonObject = JSONUtil.parseObj(consultationTime);
        //暂定
        //上午：8:30-12:00 开始时间还是存8：00
        //下午：13:30-17:30 开始时间还是存14：00
        LocalDateTime morningStart = LocalDateTime.of(localDateTime.getYear(), localDateTime.getMonthValue(), localDateTime.getDayOfMonth(), DateStrUtil.HOUR_EIGHT, DateStrUtil.MINITE_ZERO);
        LocalDateTime afternoonStart = LocalDateTime.of(localDateTime.getYear(), localDateTime.getMonthValue(), localDateTime.getDayOfMonth(), DateStrUtil.HOUR_FOURTEEN, DateStrUtil.MINITE_ZERO);
        List<Date> timeList = new ArrayList<>();
        if (Objects.equals(queryType, BusinessConstant.QueryTypeItem.DOCTOR_QUERY)) {
            LocalDateTime morningEnd = LocalDateTime.of(localDateTime.getYear(), localDateTime.getMonthValue(), localDateTime.getDayOfMonth(), DateStrUtil.HOUR_TWELVE, DateStrUtil.MINITE_ZERO);
            LocalDateTime afternoonEnd = LocalDateTime.of(localDateTime.getYear(), localDateTime.getMonthValue(), localDateTime.getDayOfMonth(), DateStrUtil.HOUR_SEVENTEEN, DateStrUtil.MINITE_THIRTY);
            cn.hutool.json.JSONArray today = JSONUtil.parseArray(jsonObject.get(localDateTime.getDayOfWeek().getValue() + ""));
            if (today.get(BusinessConstant.OffLineCureDayPart.DAY_MORNING).equals(BusinessConstant.OffLineCureStatus.OFFLINE_CURE_START) && localDateTime.isBefore(morningEnd)) {
                // 上午结束之前，可预约当天上午的号
                timeList.add(Date.from(morningStart.atZone(ZoneId.systemDefault()).toInstant()));
//                timeList.add(Date.from(afternoonStart.atZone(ZoneId.systemDefault()).toInstant()));
            }
            if (today.get(BusinessConstant.OffLineCureDayPart.DAY_AFTERNOON).equals(BusinessConstant.OffLineCureStatus.OFFLINE_CURE_START) && localDateTime.isAfter(morningEnd) && localDateTime.isBefore(afternoonEnd)) {
                // 上午结束之后，下午结束之前，可预约当天下午的号
                timeList.add(Date.from(afternoonStart.atZone(ZoneId.systemDefault()).toInstant()));
            }
            for (int day = 1; day <= TWO_WEEK_DAYS; day++) {
                getFutureCureDate(jsonObject, morningStart, afternoonStart, timeList, day);
            }
        } else {
            LocalDateTime sixteenOclock = LocalDateTime.of(localDateTime.getYear(), localDateTime.getMonthValue(), localDateTime.getDayOfMonth(), DateStrUtil.HOUR_SIXTEEN, DateStrUtil.MINITE_ZERO);
            //16:00前，可以预约次日及未来两周的号
            //16:00后，可以预约后天及未来两周的号
            if (localDateTime.isBefore(sixteenOclock)) {
                for (int day = 1; day <= TWO_WEEK_DAYS; day++) {
                    getFutureCureDate(jsonObject, morningStart, afternoonStart, timeList, day);
                }
            } else {
                for (int day = 2; day <= TWO_WEEK_DAYS; day++) {
                    getFutureCureDate(jsonObject, morningStart, afternoonStart, timeList, day);
                }
            }
        }
        return timeList;
    }

    private static void getFutureCureDate(JSONObject jsonObject, LocalDateTime morningStart, LocalDateTime afternoonStart, List<Date> timeList, int day) {
        LocalDateTime nextMorning = morningStart.plusDays(day);
        LocalDateTime nextAfternoon = afternoonStart.plusDays(day);
        cn.hutool.json.JSONArray objects = JSONUtil.parseArray(jsonObject.get(nextMorning.getDayOfWeek().getValue() + ""));
        if (objects.get(BusinessConstant.OffLineCureDayPart.DAY_MORNING).equals(BusinessConstant.OffLineCureStatus.OFFLINE_CURE_START)) {
            timeList.add(Date.from(nextMorning.atZone(ZoneId.systemDefault()).toInstant()));
        }
        if (objects.get(BusinessConstant.OffLineCureDayPart.DAY_AFTERNOON).equals(BusinessConstant.OffLineCureStatus.OFFLINE_CURE_START)) {
            timeList.add(Date.from(nextAfternoon.atZone(ZoneId.systemDefault()).toInstant()));
        }
    }

    public static Map<String, String> getYesterdayStartAndEndDate () {
        LocalDateTime now = LocalDateTime.now().minusDays(1);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String startDate = LocalDateTime.of(now.toLocalDate(), LocalTime.MIN).format(formatter);
        String endDate = LocalDateTime.of(now.toLocalDate(), LocalTime.MAX).format(formatter);
        Map<String, String> map = new HashMap<>();
        map.put("startDate", startDate);
        map.put("endDate", endDate);
        return map;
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

    /**
     * 时间类型转换
     * Date转Str
     * @param date
     * @return
     */
    public static String dateFormatter(Date date) {
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern(DATE_DAY_FORMAT);
        LocalDateTime localDateTime = LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
        return dateTimeFormatter.format(localDateTime);
    }

    public static LocalDate DateParseToLocalDate(Date date) {
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    public static LocalTime stringParseToLocalTime(String string) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(TIME_FORMAT);
        return LocalTime.parse(string, formatter);
    }

    public static boolean isSameDay(Date date1, Date date2) {
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_DAY_FORMAT);
        String strDate1 = sdf.format(date1);
        String strDate2 = sdf.format(date2);
        return Objects.equals(strDate1, strDate2);
    }

    public static Date getLocalDateDayHour(LocalDateTime localDate){
        LocalDateTime truncatedLocalDateTime = localDate.withMinute(0).withSecond(0).withNano(0);
        // 转换为 Date 对象
        return Date.from(truncatedLocalDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }

}
