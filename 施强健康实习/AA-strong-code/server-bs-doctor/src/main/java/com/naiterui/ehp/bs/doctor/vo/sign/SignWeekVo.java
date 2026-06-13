package com.naiterui.ehp.bs.doctor.vo.sign;

import java.util.List;

/**
 * Created by 王泽浩 on 2016/11/10.
 * 周签到数据
 */
public class SignWeekVo implements java.io.Serializable {
    private static final long serialVersionUID = 42028641898629190L;
    /**
     * 签到总积分
     */
    private int totalPoint;

    /**
     * 连续签到天数
     */
    private int signDays;

    /**
     * 签到或者补签获得的积分
     */
    private int signPoint;

    /**
     * 周签到数据
     */
    private List<SignDayVo> week;

    public SignWeekVo() {
    }

    public SignWeekVo(int totalPoint, int signDays, List<SignDayVo> week) {
        this.totalPoint = totalPoint;
        this.signDays = signDays;
        this.week = week;
    }

    public int getTotalPoint() {
        return totalPoint;
    }

    public void setTotalPoint(int totalPoint) {
        this.totalPoint = totalPoint;
    }

    public int getSignDays() {
        return signDays;
    }

    public void setSignDays(int signDays) {
        this.signDays = signDays;
    }

    public int getSignPoint() {
        return signPoint;
    }

    public void setSignPoint(int signPoint) {
        this.signPoint = signPoint;
    }

    public List<SignDayVo> getWeek() {
        return week;
    }

    public void setWeek(List<SignDayVo> week) {
        this.week = week;
    }

    @Override
    public String toString() {
        return "SignWeekVo{" + "totalPoint=" + totalPoint + ", signDays=" + signDays + ", signPoint=" + signPoint + ", week=" + week + '}';
    }
}
