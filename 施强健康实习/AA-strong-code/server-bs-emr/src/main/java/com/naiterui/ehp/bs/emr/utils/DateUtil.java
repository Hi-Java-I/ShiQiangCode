package com.naiterui.ehp.bs.emr.utils;

import lombok.extern.slf4j.Slf4j;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Date;

/**
 * @author liping
 * @since 2023/7/28
 */
@Slf4j
public class DateUtil {

    public static Date birthDaydateDeal(String patientBirth) {
        patientBirth = patientBirth + " 00:00:00";
        SimpleDateFormat sourceFormat = new SimpleDateFormat("yyyy-MM-dd");
        Date date = null;
        try {
            date = sourceFormat.parse(patientBirth);
        } catch (Exception e) {
            log.error("时间转换出错，入参为：{}", patientBirth);
        }
        return date;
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
}
