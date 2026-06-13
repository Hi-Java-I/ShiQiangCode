package com.naiterui.ehp.bs.patient.prodocl.resverse;

import java.util.Date;

import com.naiterui.ehp.bp.utils.date.DateUtil;

/**
 * 视频预约设置服务类
 * 用于获取用户预约时间的设置
 */
public class VideoBookingSettingsService {

    /**
     * 计算制定时间点在日历中的位置
     * VideoBookingSettingsService.calcTimepointIndexInWeekCycle()
     * @Author Amber
     * @Date 2016年7月31日
     * @since 1.0.0
     * @param time
     * @param day
     * @return
     */
    public static int calcTimepointIndexInWeekCycle(long time, String day) {
        Date date = DateUtil.parseStrToDate(day);
        return (int) (time - date.getTime() - 8 * 60 * 60 * 1000) / (30 * 60 * 1000);
    }

    /**
     * 二进制数据处理，将某位标注为0或1
     * DoctorChargeServiceImpl.markbit()
     * @Author Amber
     * @Date 2016年7月29日
     * @since 1.0.0
     * @param origin
     * @param index
     * @param mark
     * @return
     */
    public static int markBit(int origin, int index, boolean mark) {
        int t = 1 << index;
        return mark ? origin | t : origin & ~t;
    }

}
