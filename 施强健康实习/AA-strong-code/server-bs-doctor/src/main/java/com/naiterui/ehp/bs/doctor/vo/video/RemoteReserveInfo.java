package com.naiterui.ehp.bs.doctor.vo.video;

import java.io.Serializable;

/**
 * 通知搜索服务更新医生服务设置
 * @author Amber
 * @since 1.0.0
 */
public class RemoteReserveInfo implements Serializable {
    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -5157708770004457476L;
    /**
     * 时间 ：<code>reserveTime</code>
     */
    private Long reserveTime;
    /**
     * 状态，0：可约；1：不可约：<code>status</code>
     */
    private Integer status;

    public RemoteReserveInfo() {
    }

    public RemoteReserveInfo(long reserveTime, int status) {
        super();
        this.reserveTime = reserveTime;
        this.status = status;
    }

    /**
     * @return Long 取得域 reserveTime 的方法。
     */
    public Long getReserveTime() {
        return reserveTime;
    }

    /**
     * @param reserveTime 对域 reserveTime 的设置方法.
     */
    public void setReserveTime(Long reserveTime) {
        this.reserveTime = reserveTime;
    }

    /**
     * @return Integer 取得域 status 的方法。
     */
    public Integer getStatus() {
        return status;
    }

    /**
     * @param status 对域 status 的设置方法.
     */
    public void setStatus(Integer status) {
        this.status = status;
    }

}
