package com.drstrong.health.datasync.utils;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Calendar;
import java.util.Date;

public class DateUtil {

    public static long datatimeToTimestamp(LocalDateTime ldt) {
        long timestamp = ldt.toInstant(ZoneOffset.of("+8")).toEpochMilli();
        return timestamp;
    }

    public static Date getFiveMinuteBeforTime() {
        Calendar beforeTime = Calendar.getInstance();
        beforeTime.add(Calendar.MINUTE, -5);
        return beforeTime.getTime();
    }

    public static LocalDateTime dateToLocalDateTime(Date date){
        ZoneId zone = ZoneId.of("Asia/Shanghai");
        return date.toInstant().atZone(zone).toLocalDateTime();
    }
}
