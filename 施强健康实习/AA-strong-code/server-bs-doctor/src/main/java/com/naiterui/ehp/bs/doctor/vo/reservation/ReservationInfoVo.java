package com.naiterui.ehp.bs.doctor.vo.reservation;

import java.io.Serializable;
import java.util.List;

/**
 * Created by 王泽浩 on 16/7/23.
 * 医生查看视频预约列表
 */
public class ReservationInfoVo implements Serializable {

    private static final long serialVersionUID = 697082961423519074L;

    /**
     * 患者初诊
     */
    public static final int IS_FIRSTISIT = 0;

    /**
     * 患者复诊
     */
    public static final int NOT_FIRSTISIT = 1;

    /**
     * 视频没有超时
     */
    public static final int NOT_TIME_OUT = 0;

    /**
     * 视频超时
     */
    public static final int TIME_OUT = 1;

    /**
     * 详情ID
     */
    private Long reservationId;

    /**
     * 患者ID
     */
    private Long patientId;

    /**
     * 患者姓名
     */
    private String patientName;

    /**
     * 患者填写的年龄
     */
    private int reservationAge;

    /**
     * 患者填写的性别
     */
    private String reservationGenderStr;
    /**
     * 预约创建时间
     */
    private String createdAt;
    /**
     * 病情描述
     */
    private String context;
    /**
     * 订单状态（1：待付款，2：待咨询，3：已取消，4：已完成）
     */
    private Integer status;

    /**
     * 状态描述
     */
    private String statusDescribe;

    /**
     * 是否可以通话 0:可以通话 1:不可以通话
     */
    private int timeOfAdvent;

    /**
     * 视频是否超时 0:没超时 1:超时
     */
    private int timeOut;

    /**
     * 初诊复诊 0 初诊 1 复诊
     */
    private int firstisit;

    /**
     * 是否是异常视频 0：正常 1 异常
     */
    private int isExceptionVideo;

    /**
     * 患者上传的图片
     */
    private List<String> file;

    public Long getReservationId() {
        return reservationId;
    }

    public void setReservationId(Long reservationId) {
        this.reservationId = reservationId;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getContext() {
        return context;
    }

    public void setContext(String context) {
        this.context = context;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public List<String> getFile() {
        return file;
    }

    public void setFile(List<String> file) {
        this.file = file;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public String getStatusDescribe() {
        return statusDescribe;
    }

    public void setStatusDescribe(String statusDescribe) {
        this.statusDescribe = statusDescribe;
    }

    public int getTimeOut() {
        return timeOut;
    }

    public void setTimeOut(int timeOut) {
        this.timeOut = timeOut;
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

    public int getIsExceptionVideo() {
        return isExceptionVideo;
    }

    public void setIsExceptionVideo(int isExceptionVideo) {
        this.isExceptionVideo = isExceptionVideo;
    }

    public int getReservationAge() {
        return reservationAge;
    }

    public ReservationInfoVo setReservationAge(int reservationAge) {
        this.reservationAge = reservationAge;
        return this;
    }

    public String getReservationGenderStr() {
        return reservationGenderStr;
    }

    public ReservationInfoVo setReservationGenderStr(String reservationGenderStr) {
        this.reservationGenderStr = reservationGenderStr;
        return this;
    }
}
