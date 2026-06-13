package com.naiterui.ehp.bs.doctor.vo.sign;

import java.util.List;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * Created by 王泽浩 on 2016/11/10.
 * 月签到数据
 */
@ApiModel(value = "SignMonthVo", description = "月签到数据VO")
public class SignMonthVo implements java.io.Serializable {

    /**
     * 是否可以点击 可以点击
     */
    public static final int CLICK_STATE_SHOW = 0;
    /**
     * 是否可以点 不可以
     */
    public static final int CLICK_STATE_DISABLE = 1;
    private static final long serialVersionUID = -916350005274436079L;
    /**
     * 显示的是那个月的数据
     */
    @ApiModelProperty(value = "月份，yyyy-mm")
    private String date;

    /**
     * 没有连续签到天数 当月
     */
    @ApiModelProperty(value = "没有签到天数")
    private int noSignDays;

    /**
     * 这个月一号是周几 IOS不知道是周几
     */
    @ApiModelProperty(value = "这个月一号是周几")
    private int theFirstDayOfTheWeek;

    /**
     * 开通时间（服务开通时间或者是医生注册时间）
     */
    @ApiModelProperty(value = "开通时间")
    private String openDate;

    /**
     * 上一个月时间
     */
    @ApiModelProperty(value = "上一个月月份")
    private String lastDate;

    /**
     * 上一个月是否可以点击
     */
    @ApiModelProperty(value = "上一个月是否可以点击")
    private int lastDisableState;

    /**
     * 下一个月
     */
    @ApiModelProperty(value = "下一个月月份")
    private String nextDate;

    /**
     * 下一个月是否可以点击
     */
    @ApiModelProperty(value = "下一个月是否可以点击")
    private int nextDisableState;

    /**
     * 签到或者补签获得的积分
     */
    @ApiModelProperty(value = "签到或者补签获得的积分")
    private int signPoint;

    /**
     * 月数据 每一天的数据
     */
    private List<SignDayVo> month;

    /**
     * 签到描述信息
     */
    @ApiModelProperty(value = "月签到描述信息")
    private String description;

    public SignMonthVo(String date, int noSignDays, int theFirstDayOfTheWeek, String openDate, List<SignDayVo> month, String description) {
        this.date = date;
        this.noSignDays = noSignDays;
        this.theFirstDayOfTheWeek = theFirstDayOfTheWeek;
        this.openDate = openDate;
        this.month = month;
        this.description = description;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public int getNoSignDays() {
        return noSignDays;
    }

    public void setNoSignDays(int noSignDays) {
        this.noSignDays = noSignDays;
    }

    public int getTheFirstDayOfTheWeek() {
        return theFirstDayOfTheWeek;
    }

    public void setTheFirstDayOfTheWeek(int theFirstDayOfTheWeek) {
        this.theFirstDayOfTheWeek = theFirstDayOfTheWeek;
    }

    public List<SignDayVo> getMonth() {
        return month;
    }

    public void setMonth(List<SignDayVo> month) {
        this.month = month;
    }

    public String getOpenDate() {
        return openDate;
    }

    public void setOpenDate(String openDate) {
        this.openDate = openDate;
    }

    public String getLastDate() {
        return lastDate;
    }

    public void setLastDate(String lastDate) {
        this.lastDate = lastDate;
    }

    public int getLastDisableState() {
        return lastDisableState;
    }

    public void setLastDisableState(int lastDisableState) {
        this.lastDisableState = lastDisableState;
    }

    public String getNextDate() {
        return nextDate;
    }

    public void setNextDate(String nextDate) {
        this.nextDate = nextDate;
    }

    public int getNextDisableState() {
        return nextDisableState;
    }

    public void setNextDisableState(int nextDisableState) {
        this.nextDisableState = nextDisableState;
    }

    public int getSignPoint() {
        return signPoint;
    }

    public void setSignPoint(int signPoint) {
        this.signPoint = signPoint;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return "SignMonthVo{" + "date='" + date + '\'' + ", noSignDays=" + noSignDays + ", theFirstDayOfTheWeek="
                + theFirstDayOfTheWeek + ", openDate='" + openDate + '\'' + ", lastDate='" + lastDate + '\'' + ", lastDisableState="
                + lastDisableState + ", nextDate='" + nextDate + '\'' + ", nextDisableState=" + nextDisableState + ", signPoint=" + signPoint
                + ", month=" + month + ", description=" + description + '}';
    }
}
