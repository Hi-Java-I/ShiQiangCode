package com.naiterui.ehp.bs.doctor.vo.reservation;

/**
 * Created by 王泽浩 on 16/7/28.
 * 结束视频返回信息
 */
public class EndVideo implements java.io.Serializable {
    private static final long serialVersionUID = -1061210790488029679L;

    /**
     * 预约ID
     */
    private Long reservationId;

    /**
     * 视频开启的ID
     */
    private Long videoDurationId;

    /**
     * 订单金额
     */
    private long amount;

    /**
     * 初诊复诊 0 初诊 1 复诊
     */
    private int firstisit;

    /**
     * 是否可以通话 0:可以通话 1:不可以通话
     */
    private int timeOfAdvent;

    /**
     * 通话时长
     */
    private int openMs;

    /**
     * 是否有效视频 0:有效 1:无效
     */
    private int valid;

    public long getAmount() {
        return amount;
    }

    public void setAmount(long amount) {
        this.amount = amount;
    }

    public int getFirstisit() {
        return firstisit;
    }

    public void setFirstisit(int firstisit) {
        this.firstisit = firstisit;
    }

    public int getTimeOfAdvent() {
        return timeOfAdvent;
    }

    public void setTimeOfAdvent(int timeOfAdvent) {
        this.timeOfAdvent = timeOfAdvent;
    }

    public int getOpenMs() {
        return openMs;
    }

    public void setOpenMs(int openMs) {
        this.openMs = openMs;
    }

    public Long getVideoDurationId() {
        return videoDurationId;
    }

    public void setVideoDurationId(Long videoDurationId) {
        this.videoDurationId = videoDurationId;
    }

    public int getValid() {
        return valid;
    }

    public void setValid(int valid) {
        this.valid = valid;
    }

    public Long getReservationId() {
        return reservationId;
    }

    public void setReservationId(Long reservationId) {
        this.reservationId = reservationId;
    }

    @Override
    public String toString() {
        return "EndVideo{" + "reservationId=" + reservationId + ", videoDurationId=" + videoDurationId + ", amount=" + amount + ", firstisit="
                + firstisit + ", timeOfAdvent=" + timeOfAdvent + ", openMs=" + openMs + ", valid=" + valid + '}';
    }
}
