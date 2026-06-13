package com.drstrong.health.message.util;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

/**
 * @Auther: yaofeng
 * @Date: 2024/10/10 10:56
 * @Description: 时间工具类
 */
public class DateUtils {

    public static Date parseLocalDateTimeToDate(LocalDateTime localDateTime){
        Instant instant = localDateTime.atZone(ZoneId.systemDefault()).toInstant();
        Date date = Date.from(instant);
        return date;
    }
}
