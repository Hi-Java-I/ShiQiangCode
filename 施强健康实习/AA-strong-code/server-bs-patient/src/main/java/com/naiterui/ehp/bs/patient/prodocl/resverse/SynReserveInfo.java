package com.naiterui.ehp.bs.patient.prodocl.resverse;

import java.io.Serializable;

public class SynReserveInfo implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -570693354933426990L;

    private Long reserveTime;

    private Integer status;

    public Long getReserveTime() {
        return this.reserveTime;
    }

    public void setReserveTime(Long reserveTime) {
        this.reserveTime = reserveTime;
    }

    public Integer getStatus() {
        return this.status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

}
