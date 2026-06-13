package com.naiterui.ehp.bs.doctor.utils;

import java.util.Date;

import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;

/**
 * Created by 王泽浩 on 16/7/26.
 * 视频预约工具类
 */
public class ReservationUtil {

    /**
     * 是否到达预约时间
     * @param reachreservationDate 预约时间
     * @param nowDate 当前时间
     * @return 没有到达当前时间:false 到达当前时间:true
     */
    public static boolean isReachReservationTime(Date reachreservationDate, Date nowDate) {
        return reachreservationDate.getTime() >= nowDate.getTime();
    }

    /**
     * 传入视频预约时间,判断视频是否超时
     * @param date 视频预约时间
     * @return
     */
    public static boolean videoTimeOut(Date date) {
        int timeOut = ConfigUtil.getInt("reservation.video.service.timeout");
        Date addTimeOut = DateUtil.addMinutes(date, timeOut);
        return addTimeOut.getTime() <= System.currentTimeMillis();
    }

    /**
     * 是否可以发起视频 返回0：可以 1：不可以
     * ReservationUtil.timeOfAdvent()
     * @Author wangzehao
     * @Date 2016年8月4日
     * @since 1.0.0
     * @param reachreservationDate 预约时间
     * @param nowDate
     * @return
     */
    public static int timeOfAdvent(Date reachreservationDate) {
        return System.currentTimeMillis() > reachreservationDate.getTime() && !ReservationUtil.videoTimeOut(reachreservationDate) ? 0 : 1;
    }

}
