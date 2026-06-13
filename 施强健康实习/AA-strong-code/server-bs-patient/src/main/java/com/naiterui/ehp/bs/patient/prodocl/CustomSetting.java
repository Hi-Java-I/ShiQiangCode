package com.naiterui.ehp.bs.patient.prodocl;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * 视频预约自定义设置
 * @author Amber
 * @since 1.0.0
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class CustomSetting implements Serializable {
    /**
     * 预约设置，出诊：<code>RESERVE_STATUE_OK</code>
     */
    public static final int RESERVE_STATUE_OK = 0;
    /**
     * 预约设置，不出诊：<code>RESERVE_STATUE_CANCLE</code>
     */
    public static final int RESERVE_STATUE_CANCLE = 1;
    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -5162392144273142748L;
    /**
     * 时间点毫秒值：<code>time</code>
     */
    private Long time;
    /**
     * 状态，0：出诊；1：不出诊：<code>ststus</code>
     */
    private Integer ststus;

    /**
     * @return Long 取得域 time 的方法。
     */
    public Long getTime() {
        return time;
    }

    /**
     * @param time 对域 time 的设置方法.
     */
    public void setTime(Long time) {
        this.time = time;
    }

    /**
     * @return Integer 取得域 ststus 的方法。
     */
    public Integer getStstus() {
        return ststus;
    }

    /**
     * @param ststus 对域 ststus 的设置方法.
     */
    public void setStstus(Integer ststus) {
        this.ststus = ststus;
    }

}
