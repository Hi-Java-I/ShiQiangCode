package com.naiterui.ehp.bs.doctor.prodocl.resverse;

import java.io.Serializable;
import java.util.List;

public class WeekTimeSettings implements Cloneable, Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -4238059202131823363L;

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

    /**
     * @return int 取得域 week 的方法。
     */
    public int getWeek() {
        return week;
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
        return date;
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
        return timeSettings;
    }

    /**
     * @param timeSettings 对域 timeSettings 的设置方法.
     */
    public void setTimeSettings(List<TimeSetting> timeSettings) {
        this.timeSettings = timeSettings;
    }
}
