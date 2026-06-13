package com.naiterui.ehp.bs.patient.utils;

import java.util.Date;

import org.slf4j.Logger;

import org.slf4j.LoggerFactory;
import com.naiterui.ehp.bp.utils.date.DateUtil;

public class ReservationTimeUtil {

    public static final String DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm";

    public static final int MIN = 30;

    public static final Logger LOGGER = LoggerFactory.getLogger(ReservationTimeUtil.class);

    /**
     * 拼接预约时间 如：2016-07-22 14:30-15:00
     * ReservationTimeUtil.getReservationTime()
     * @Author YongYang
     * @Date 2016年7月22日
     * @since 1.0.0
     * @param startAt
     * @return
     */
    public static String getReservationTime(Long startAt) {
        StringBuilder sb = new StringBuilder();
        Date startDate = new Date(startAt);
        String dateStr = DateUtil.formatDate(startDate, DATE_TIME_FORMAT);
        sb.append(dateStr);
        sb.append("-");
        Date endDate = DateUtil.addMinutes(startDate, MIN);
        String endStr = DateUtil.formatDate(endDate, DATE_TIME_FORMAT);
        sb.append(endStr.substring(endStr.length() - 5));
        LOGGER.info("reservationTime：{}", sb.toString());
        return sb.toString();
    }

}
