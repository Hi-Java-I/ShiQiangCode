package com.naiterui.ehp.bs.doctor.prodocl;

/**
 * 一小时或者次日未购买待发送
 * @author fanjd
 * @since 1.0.0
 */
public class RecomOneHourOrSecondDay extends CommonNotice {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -6836153455624041324L;
    // 微信type
    private String type;
    // 医生id
    private Long doctorId;
    // 医生姓名
    private String doctorName;
    // 推荐id
    private Long recommendId;
    // 推荐时间
    private String recommendTime;
    // 推荐内容
    private String recommendContent;
    // 患者id
    private Long patientId;
    // 微信固定值
    private String patientOpenid;
    // 微信key
    private String key;
    // 微信类型 1小时--1 可配置小时数--2
    private Integer timeOutStatus;

    public RecomOneHourOrSecondDay(String type, Long doctorId, String doctorName, Long recommendId, String recommendTime, String recommendContent,
            Long patientId, String patientOpenid, String key, Integer timeOutStatus) {
        super();
        this.type = type;
        this.doctorId = doctorId;
        this.doctorName = doctorName;
        this.recommendId = recommendId;
        this.recommendTime = recommendTime;
        this.recommendContent = recommendContent;
        this.patientId = patientId;
        this.patientOpenid = patientOpenid;
        this.key = key;
        this.timeOutStatus = timeOutStatus;
    }

    public String getType() {
        return type;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public Long getRecommendId() {
        return recommendId;
    }

    public String getRecommendTime() {
        return recommendTime;
    }

    public String getRecommendContent() {
        return recommendContent;
    }

    public Long getPatientId() {
        return patientId;
    }

    public String getPatientOpenid() {
        return patientOpenid;
    }

    public String getKey() {
        return key;
    }

    public Integer getTimeOutStatus() {
        return timeOutStatus;
    }

    @Override
    public String toString() {
        return "OneOrLastDay [type=" + type + ", doctorId=" + doctorId + ", doctorName=" + doctorName + ", recommendId=" + recommendId
                + ", recommendTime=" + recommendTime + ", recommendContent=" + recommendContent + ", patientId=" + patientId + ", patientOpenid="
                + patientOpenid + ", key=" + key + ", timeOutStatus=" + timeOutStatus + "]";
    }

}
