package com.naiterui.ehp.bs.patient.prodocl.resverse;

import java.util.ArrayList;
import java.util.List;

public class WeekTimeSettings implements Cloneable {

    /**
     * 周几，0~6；0为周日：<code>week</code>
     */
    private int week;

    /**
     * 日期，年月日：<code>date</code>
     */
    private String date;

    /**
     * 时间点出诊情况：<code>timeSettings</code>
     */
    private List<TimeSetting> timeSettings;

    @Override
    public WeekTimeSettings clone() {
        WeekTimeSettings w;
        try {
            w = (WeekTimeSettings) super.clone();
            List<TimeSetting> list = new ArrayList<>();
            w.setTimeSettings(list);
            for (TimeSetting timeSetting : this.timeSettings) {
                list.add(timeSetting.clone());
            }
        } catch (CloneNotSupportedException e) {
            e.printStackTrace();
            w = null;
        }
        return w;
    }

    /**
     * @return int 取得域 week 的方法。
     */
    public int getWeek() {
        return this.week;
    }

    /**
     * @param week 对域 week 的设置方法.
     */
    public void setWeek(int week) {
        this.week = week;
    }

    /**
     * @return String 取得域 date 的方法。
     */
    public String getDate() {
        return this.date;
    }

    /**
     * @param date 对域 date 的设置方法.
     */
    public void setDate(String date) {
        this.date = date;
    }

    /**
     * @return List<TimeSetting> 取得域 timeSettings 的方法。
     */
    public List<TimeSetting> getTimeSettings() {
        return this.timeSettings;
    }

    /**
     * @param timeSettings 对域 timeSettings 的设置方法.
     */
    public void setTimeSettings(List<TimeSetting> timeSettings) {
        this.timeSettings = timeSettings;
    }
}
