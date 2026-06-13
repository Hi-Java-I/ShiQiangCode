package com.naiterui.ehp.bs.doctor.utils.video;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import com.naiterui.ehp.bs.doctor.vo.video.RemoteReserveInfo;

/**
 * @author guoyongxiang
 * @since 1.0.0
 */
public class IndexUtils {

    /** 起始时间点(小时) */
    private static final int START_HOUR = 8;
    /** 时间间隔步长值(分钟) */
    private static final int STEP_MINUTE = 30;
    /** 时间点数量 */
    public static final int TIME_POINT_COUNT = 30;

    private static final int[] WEEK = { 2, 3, 4, 5, 6, 7, 1 };

    /**
     * 将服务时间当天2进制表示时间段转换成时间点与状态列表
     * IndexUtils.getReserveInfoToTime()
     * @Author guoyongxiang
     * @Date 2016年8月3日
     * @param reserveTimeNum
     * @since 1.0.0
     * @return
     */
    public static List<RemoteReserveInfo> getReserveInfoToTime(int week, int reserveTimeNum) {
        List<RemoteReserveInfo> remoteReserveInfos = new ArrayList<>();
        Calendar calendar = Calendar.getInstance();
        for (int i = 0; i < TIME_POINT_COUNT; i++) {
            int status = (reserveTimeNum & (0x1 << i)) >> i;
            if (i == 0) {
                calendar.setTime(new Date());
                int firstWeek = calendar.get(Calendar.DAY_OF_WEEK);
                calendar.setFirstDayOfWeek(firstWeek);
                calendar.set(Calendar.DAY_OF_WEEK, WEEK[week - 1]);

                calendar.set(Calendar.HOUR_OF_DAY, START_HOUR);
                calendar.set(Calendar.MINUTE, 0);
                calendar.set(Calendar.SECOND, 0);
                calendar.set(Calendar.MILLISECOND, 0);
            } else {
                calendar.add(Calendar.MINUTE, STEP_MINUTE);
            }
            RemoteReserveInfo reserveInfo = new RemoteReserveInfo(calendar.getTimeInMillis(), status);
            remoteReserveInfos.add(reserveInfo);
        }
        return remoteReserveInfos;
    }
}