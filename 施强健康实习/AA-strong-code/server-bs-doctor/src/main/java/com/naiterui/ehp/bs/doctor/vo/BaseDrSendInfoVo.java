package com.naiterui.ehp.bs.doctor.vo;

import java.io.Serializable;

public class BaseDrSendInfoVo implements Serializable{

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -8777725275972669462L;

    private Long totalNum;

    private Long lastNum;

    public Long getTotalNum() {
        return totalNum;
    }

    public void setTotalNum(Long totalNum) {
        this.totalNum = totalNum;
    }

    public Long getLastNum() {
        return lastNum;
    }

    public void setLastNum(Long lastNum) {
        this.lastNum = lastNum;
    }

    @Override
    public String toString() {
        return "BaseDrSendInfo [totalNum=" + totalNum + ", lastNum=" + lastNum + "]";
    }

}
