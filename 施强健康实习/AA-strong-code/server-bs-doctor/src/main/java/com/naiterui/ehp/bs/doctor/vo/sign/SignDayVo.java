package com.naiterui.ehp.bs.doctor.vo.sign;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * Created by 王泽浩 on 2016/11/10.
 * 一天的签到信息
 */
@ApiModel(value = "SignDayVo", description = "签到天数据")
public class SignDayVo implements java.io.Serializable {

    private static final long serialVersionUID = 3118179801082696483L;

    /**
     * 签到状态 已经签到
     */
    public static final int SIGN_STATE_IS = 1;
    /**
     * 签到状态 未签到
     */
    public static final int SIGN_STATE_NO = 2;
    /**
     * 签到状态 不可签到
     */
    public static final int SIGN_STATE_NOT_ALLOW = 3;
    /**
     * 其他日期
     */
    public static final int DAY_STATE_OTHERS = 0;
    /**
     * 今天
     */
    public static final int DAY_STATE_TODAY = 1;
    /**
     * 明天
     */
    public static final int DAY_STATE_TOMORROW = 2;

    /** 显示文本：签到 */
    public static final String SHOW_TEXT_SIGN = "签到";
    /** 显示文本：补签 */
    public static final String SHOW_TEXT_FETCH_SIGN = "补签";
    /** 显示空白 */
    public static final String SHOW_TEXT_BLANK = "";
    /** 显示文本：已失效 */
    public static final String SHOW_TEXT_INVALID = "已失效";

    /**
     * 日期
     */
    @ApiModelProperty(value = "签到日期，yyyy-MM-dd")
    private String date;

    /**
     * 签到状态 1已经签到 2未签到 3 不可签到
     */
    @ApiModelProperty(value = "签到状态 1已经签到 2未签到 3 不可签到")
    private int signState;

    /**
     * 显示文本
     */
    @ApiModelProperty(value = "显示文本")
    private String showText;

    /**
     * 1今天 2明天
     */
    @ApiModelProperty(value = "日期描述: 0.其他  1.今天  2.明天")
    private int dayDesc = SignDayVo.DAY_STATE_OTHERS;

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public int getSignState() {
        return signState;
    }

    public void setSignState(int signState) {
        this.signState = signState;
    }

    public String getShowText() {
        return showText;
    }

    public void setShowText(String showText) {
        this.showText = showText;
    }

    public int getDayDesc() {
        return dayDesc;
    }

    public void setDayDesc(int dayDesc) {
        this.dayDesc = dayDesc;
    }

    @Override
    public String toString() {
        return "SignDayVo{" + "date='" + date + '\'' + ", signState=" + signState + ", showText='" + showText + '\'' + ", dayDesc=" + dayDesc + '}';
    }
}
