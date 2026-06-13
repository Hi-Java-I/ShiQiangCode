package com.naiterui.ehp.bs.doctor.prodocl.resverse;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;

import com.naiterui.ehp.bp.domain.PatientReservation;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bs.doctor.prodocl.CustomSetting;

/**
 * 视频预约设置服务类
 * 用于获取用户预约时间的设置
 */
public class VideoBookingSettingsService {
    /**
     * 可设置的预约时间起点
     */
    private static final int BEGIN_HOUR = 8;

    /**
     * 可设置的预约时间止点
     */
    private static final int END_HOUR = 22;

    /**
     * 预约时间点的时间间隔 单位：分钟
     */
    private static final int TIME_LONG = 30;

    /**
     * 生成的日历范围 单位：周
     */
    private static final int CALENDAR_RANGE = 10;

    /**
     * 根据当前时间范围生成的《当前周》-未来{CALENDAR_RANGE}周的日历
     */
    private static List<WeekTimeSettings> weekTimeSettings;

    /**
     * 根据当前时间生成《当天》后一周的日历：<code>recentlyWeekTimeSettings</code>
     */
    private static List<WeekTimeSettings> recentlyWeekTimeSettings;

    /**
     * 静态初始化日历
     */
    static {
        weekTimeSettings = generateTenWeeksSettings();
        recentlyWeekTimeSettings = generateRecentlyWeekSettings();
    }

    /**
     * 获取《当天》后最近一周日历
     * VideoBookingSettingsService.getRecentlyWeekTimeSettings()
     * @Author Amber
     * @Date 2016年8月1日
     * @since 1.0.0
     * @return
     */
    public static List<WeekTimeSettings> getRecentlyWeekTimeSettings() {
        // 实时生成，TODO：改缓存
        recentlyWeekTimeSettings = generateRecentlyWeekSettings();
        // clone calendar from memory
        List<WeekTimeSettings> weekTimeSettings = new ArrayList<>();
        for (WeekTimeSettings w : recentlyWeekTimeSettings) {
            WeekTimeSettings nw = copyWeekTimeSettings(w);

            weekTimeSettings.add(nw);
        }
        return weekTimeSettings;
    }

    private static WeekTimeSettings copyWeekTimeSettings(WeekTimeSettings w) {
        List<TimeSetting> nwsl = new ArrayList<>();

        List<TimeSetting> wsl = w.getTimeSettings();
        nwsl.addAll(wsl);

        WeekTimeSettings nw = new WeekTimeSettings();
        nw.setWeek(w.getWeek());
        nw.setDate(w.getDate());
        nw.setTimeSettings(nwsl);

        return nw;
    }

    /**
     * 获取《当周》起10周日历信息
     * VideoBookingSettingsService.getWeekTimeSettings()
     * @Author Amber
     * @Date 2016年8月1日
     * @since 1.0.0
     * @return
     */
    public static List<WeekTimeSettings> getWeekTimeSettings() {
        // 实时生成日历，TODO：改缓存
        weekTimeSettings = generateTenWeeksSettings();
        // clone calendar from memory
        List<WeekTimeSettings> weekTimeSettingsClone = new ArrayList<>();
        for (WeekTimeSettings w : weekTimeSettings) {
            WeekTimeSettings nw = copyWeekTimeSettings(w);

            weekTimeSettingsClone.add(nw);
        }
        return weekTimeSettingsClone;
    }

    /**
     * 标记指定用户周循环设置到当前日历中
     */
    public static void markWeeklySettingsByWeek(List<WeekTimeSettings> targetSettings, List<String> weeklySettings, int weekNum) {

        if (targetSettings == null || weeklySettings == null || weeklySettings.size() == 0) {
            return;
        }

        // Apply custom settings to the already generated calendar
        for (String weeklySetting : weeklySettings) {

            // user time point setting
            String[] settingtimepoints = StringUtils.split(weeklySetting);

            // week
            int week = Integer.parseInt(settingtimepoints[0]);

            // get user setting time point by time express and calc index for
            // giving setting in week cycle array
            int index = calcTimepointIndexInWeekCycle(settingtimepoints);

            // index week in calendar array
            for (int m = week - 1, n = 0; n < weekNum; n++, m += Calendar.SATURDAY) {

                // week setting object
                WeekTimeSettings weekTimeSettings = targetSettings.get(m);
                TimeSetting setting = weekTimeSettings.getTimeSettings().get(index);
                // 周循环选中
                setting.setSelected(TimeSetting.SELECTED_STATUE_OK);
                setting.setOperationType(TimeSetting.OPERATION_TYPE_WEEK);
            }
        }

    }

    /**
     * 标记指定用户周循环设置到当前日历中
     */
    public static void markWeeklySettingsByDay(List<WeekTimeSettings> targetSettings, List<String> weeklySettings) {

        if (targetSettings == null || weeklySettings == null || weeklySettings.size() == 0) {
            return;
        }

        // map存储周循环设置信息
        Map<Integer, List<String[]>> weeklyMap = new HashMap<>();

        // Apply custom settings to the already generated calendar
        for (String weeklySetting : weeklySettings) {

            // user time point setting
            String[] settingtimepoints = StringUtils.split(weeklySetting);
            // week
            Integer week = Integer.parseInt(settingtimepoints[0]);

            List<String[]> points = weeklyMap.get(week);
            if (points == null) {
                points = new ArrayList<>();
                weeklyMap.put(week, points);
            }
            points.add(settingtimepoints);

        }

        // 循环设置日历
        for (WeekTimeSettings weekTimeSettings : targetSettings) {
            // 周几
            int week = weekTimeSettings.getWeek();
            if (week == 0) {
                week = 7;
            }
            // 获取周几的时间点的周循环设置信息
            List<String[]> points = weeklyMap.get(week);

            if (points == null) {
                continue;
            }

            // 修改日历选中信息
            for (String[] pointArr : points) {
                int index = calcTimepointIndexInWeekCycle(pointArr);
                TimeSetting setting = weekTimeSettings.getTimeSettings().get(index);
                // 周循环选中
                setting.setSelected(TimeSetting.SELECTED_STATUE_OK);
                setting.setOperationType(TimeSetting.OPERATION_TYPE_WEEK);
            }
        }

    }

    /**
     * 计算周循环设置在最近一周毫秒值分布
     * VideoBookingSettingsService.getSettingPointsTime()
     * @Author Amber
     * @Date 2016年8月4日
     * @since 1.0.0
     * @param weekTimeSettings
     * @param weeklyCycle
     * @return
     */
    public static List<Long> getSettingPointsTime(List<WeekTimeSettings> weekTimeSettings, List<String> weeklyCycle) {
        List<Long> pointsTimeList = new ArrayList<>();

        for (String aWeeklyCycle : weeklyCycle) {

            // user time point setting
            String[] settingtimepoints = StringUtils.split(aWeeklyCycle);
            // week
            Integer week = Integer.parseInt(settingtimepoints[0]);

            if (week == Calendar.SATURDAY) {
                week = 0;
            }
            // 寻找周循环设置最近一周内时间毫秒值
            for (WeekTimeSettings weekTimeSetting : weekTimeSettings) {
                if (weekTimeSetting.getWeek() == week) {
                    int index = calcTimepointIndexInWeekCycle(settingtimepoints);
                    TimeSetting timeSetting = weekTimeSetting.getTimeSettings().get(index);
                    pointsTimeList.add(timeSetting.getTimepoint());
                    break;
                }
            }

        }
        return pointsTimeList;
    }

    /**
     * 标记用户自定义的出诊时间点
     */
    public static void markUserCustomSettings(List<WeekTimeSettings> targetSettings, List<CustomSetting> customSettings) {
        if (targetSettings == null || customSettings == null) {
            return;
        }
        for (CustomSetting customSetting : customSettings) {
            Long datePoint = customSetting.getTime();
            String day = DateUtil.formatDate(new Date(datePoint), DateUtil.DATE_FORMAT);
            int selectStatus = customSetting.getSelected();
            for (WeekTimeSettings weekTimeSetting : targetSettings) {
                if (weekTimeSetting.getDate().equals(day)) {
                    TimeSetting timeSetting = weekTimeSetting.getTimeSettings().get(calcTimepointIndexInWeekCycle(datePoint));
                    // 个性化设置选中
                    timeSetting.setSelected(selectStatus);
                    timeSetting.setOperationType(TimeSetting.OPERATION_TYPE_DAY);
                }
            }
        }
    }

    /**
     * 生成当前周开始十周日历
     * VideoBookingSettingsService.generateTenWeeksSettings()
     * @Author Amber
     * @Date 2016年8月1日
     * @since 1.0.0
     * @return
     */
    private static List<WeekTimeSettings> generateTenWeeksSettings() {

        // calc begin point 初始化开始时间
        Calendar c = Calendar.getInstance();
        c.setFirstDayOfWeek(Calendar.MONDAY);
        int currentDay = c.get(Calendar.DAY_OF_WEEK) - 1;
        if (currentDay > 1) {
            c.add(Calendar.DAY_OF_YEAR, -currentDay + 1);
        }
        if (currentDay == 0) {
            c.add(Calendar.DAY_OF_YEAR, -6);
        }

        return generateWeekCycle(c, CALENDAR_RANGE);
    }

    /**
     * 生成当天最近一周日历
     * VideoBookingSettingsService.generateRecentlyWeekCycle()
     * @Author Amber
     * @Date 2016年8月1日
     * @since 1.0.0
     * @return
     */
    private static List<WeekTimeSettings> generateRecentlyWeekSettings() {
        // calc begin point 初始化开始时间
        Calendar c = Calendar.getInstance();
        c.setFirstDayOfWeek(Calendar.MONDAY);
        return generateWeekCycle(c, 1);
    }

    /**
     * 生成{CALENDAR_RANGE}周的日历
     */
    private static List<WeekTimeSettings> generateWeekCycle(Calendar c, int weekNum) {

        // result
        List<WeekTimeSettings> list = new ArrayList<>();

        // generate weeks
        for (int i = 0; i < weekNum; i++) {

            // cycle generate weeks
            for (int j = 0; j < Calendar.SATURDAY; j++) {
                // 生成当天日历
                WeekTimeSettings w2 = generateDaySettings(c);
                list.add(w2);
                // add day 下一天
                c.add(Calendar.DAY_OF_YEAR, 1);
            }
        }

        return list;
    }

    /**
     * 生成指定某天的日历
     * VideoBookingSettingsService.generateDaySettings()
     * @Author Amber
     * @Date 2016年8月6日
     * @since 1.0.0
     * @param c
     * @return
     */
    public static WeekTimeSettings generateDaySettings(Calendar c) {
        Calendar calendar = (Calendar) c.clone();
        // date format
        DateFormat df = new SimpleDateFormat("yyyy-MM-dd");

        WeekTimeSettings w2 = new WeekTimeSettings();
        w2.setWeek(calendar.get(Calendar.DAY_OF_WEEK) - 1);
        w2.setDate(df.format(calendar.getTime()));

        // generate time points
        List<TimeSetting> timeSettings = new ArrayList<>();
        w2.setTimeSettings(timeSettings);
        calendar.set(Calendar.HOUR_OF_DAY, BEGIN_HOUR);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        while (calendar.get(Calendar.HOUR_OF_DAY) <= END_HOUR) {
            TimeSetting ts = new TimeSetting();
            ts.setTimepoint(calendar.getTimeInMillis());
            timeSettings.add(ts);
            calendar.add(Calendar.MINUTE, TIME_LONG);
        }

        return w2;
    }

    /**
     * 计算用户指定的设置信息在日历中的位置
     */
    private static int calcTimepointIndexInWeekCycle(String[] settingtimepoints) {
        return (int) ((Integer.parseInt(settingtimepoints[1]) + Float.parseFloat(settingtimepoints[2]) / 60 - BEGIN_HOUR) * 2);
    }

    /**
     * 计算制定时间点在日历中的位置
     * VideoBookingSettingsService.calcTimepointIndexInWeekCycle()
     * @Author Amber
     * @Date 2016年7月31日
     * @since 1.0.0
     * @param time
     * @return
     */
    public static int calcTimepointIndexInWeekCycle(long time) {
        String day = DateUtil.parseDateToString(new Date(time), DateUtil.DATE_FORMAT);
        Date date = DateUtil.parseStrToDate(day);
        return (int) (time - date.getTime() - 8 * 60 * 60 * 1000) / (30 * 60 * 1000);
    }

    /**
     * 更新已预约状态
     * VideoBookingSettingsService.markBookingStatus()
     * @Author Amber
     * @Date 2016年8月2日
     * @since 1.0.0
     * @param targetSettings
     * @param reservations
     */
    public static void markBookingStatus(List<WeekTimeSettings> targetSettings, List<PatientReservation> reservations) {
        if (targetSettings == null || reservations == null) {
            return;
        }

        for (PatientReservation reservation : reservations) {
            Long datePoint = reservation.getStartAt();
            String day = DateUtil.formatDate(new Date(datePoint), DateUtil.DATE_FORMAT);
            for (WeekTimeSettings weekTimeSetting : targetSettings) {
                if (weekTimeSetting.getDate().equals(day)) {
                    TimeSetting timeSetting = weekTimeSetting.getTimeSettings().get(calcTimepointIndexInWeekCycle(datePoint));
                    // 已预约
                    timeSetting.setBookingStatus(TimeSetting.STATUS_BOOKED);
                }
            }
        }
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
