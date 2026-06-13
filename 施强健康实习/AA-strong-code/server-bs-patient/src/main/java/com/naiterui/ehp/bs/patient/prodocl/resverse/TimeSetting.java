package com.naiterui.ehp.bs.patient.prodocl.resverse;

public class TimeSetting implements Cloneable {

    /**
     * 医生设置选中状态--已选中：<code>SELECTED_STATUE_OK</code>
     */
    public static final int SELECTED_STATUE_OK = 1;
    /**
     * 医生设置选中状态--取消选中：<code>SELECTED_STATUE_CANCLE</code>
     */
    public static final int SELECTED_STATUE_CANCLE = 0;
    /**
     * 操作类型-周循环：<code>OPERATION_TYPE_WEEK</code>
     */
    public static final int OPERATION_TYPE_WEEK = 1;
    /**
     * 操作类型-每天自定义：<code>OPERATION_TYPE_DAY</code>
     */
    public static final int OPERATION_TYPE_DAY = 2;
    /**
     * 已预约：<code>STATUS_BOOKED</code>
     */
    public static final int STATUS_BOOKED = 1;
    /**
     * 未预约：<code>STATUS_NOBOOKED</code>
     */
    public static final int STATUS_NOBOOKED = 0;

    /**
     * 时间点：<code>timepoint</code>
     */
    private long timepoint;

    /**
     * 选中状态，0：未选中；1：选中，默认未选中：<code>selected</code>
     */
    private int selected = SELECTED_STATUE_CANCLE;

    /**
     * 操作类型，1：周循环；2：个性化，默认周循环：<code>selectedType</code>
     */
    private int operationType = OPERATION_TYPE_WEEK;
    /**
     * 预定状态，0：未预约；1：已预约；默认未预约：<code>bookingStatus</code>
     */
    private int bookingStatus = STATUS_NOBOOKED;

    @Override
    public TimeSetting clone() {
        try {
            return (TimeSetting) super.clone();
        } catch (CloneNotSupportedException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * @return String 取得域 timepoint 的方法。
     */
    public long getTimepoint() {
        return this.timepoint;
    }

    /**
     * @param timepoint 对域 timepoint 的设置方法.
     */
    public void setTimepoint(long timepoint) {
        this.timepoint = timepoint;
    }

    /**
     * @return byte 取得域 selected 的方法。
     */
    public int getSelected() {
        return this.selected;
    }

    /**
     * @param selected 对域 selected 的设置方法.
     */
    public void setSelected(int selected) {
        this.selected = selected;
    }

    /**
     * @return int 取得域 operationType 的方法。
     */
    public int getOperationType() {
        return this.operationType;
    }

    /**
     * @param operationType 对域 operationType 的设置方法.
     */
    public void setOperationType(int operationType) {
        this.operationType = operationType;
    }

    /**
     * @return int 取得域 bookingStatus 的方法。
     */
    public int getBookingStatus() {
        return this.bookingStatus;
    }

    /**
     * @param bookingStatus 对域 bookingStatus 的设置方法.
     */
    public void setBookingStatus(int bookingStatus) {
        this.bookingStatus = bookingStatus;
    }

}
