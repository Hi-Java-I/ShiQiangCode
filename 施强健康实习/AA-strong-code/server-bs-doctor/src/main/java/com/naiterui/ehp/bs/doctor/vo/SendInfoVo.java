package com.naiterui.ehp.bs.doctor.vo;

public class SendInfoVo extends BaseDrSendInfoVo {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 5333247290657833568L;

    private Long currentTime;


    public Long getCurrentTime() {
        return currentTime;
    }

    public void setCurrentTime(Long currentTime) {
        this.currentTime = currentTime;
    }

    @Override
    public String toString() {
        return "SendInfoVo [currentTime=" + currentTime + "]";
    }

}
