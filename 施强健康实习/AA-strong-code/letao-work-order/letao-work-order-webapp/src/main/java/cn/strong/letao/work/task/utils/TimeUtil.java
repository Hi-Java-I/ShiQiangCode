package cn.strong.letao.work.task.utils;

/**
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/22 11:27.
 */
public class TimeUtil {
    private TimeUtil() {}

    public static String getTextByMinute(int minute) {
        if (minute < 60) {
            return minute + "分钟";
        }
        long hour = minute / 60;
        minute = minute % 60;
        if (hour < 24) {
            if (minute == 0) {
                return hour + "小时";
            }
            return hour + "小时" + minute + "分钟";
        }
        long day = hour / 24;
        hour = hour % 24;
        if (hour == 0) {
            return day + "天";
        }
        return day + "天" + hour + "小时";

    }
}
