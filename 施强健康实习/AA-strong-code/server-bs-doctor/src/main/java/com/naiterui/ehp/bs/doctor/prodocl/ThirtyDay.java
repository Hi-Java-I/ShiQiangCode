package com.naiterui.ehp.bs.doctor.prodocl;

/**
 * 30天未购买
 * @author fanjd
 * @since 1.0.0
 */
public class ThirtyDay extends CommonNotice {
    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 2877374537945051664L;
    // 患者id
    private Long patientId;
    // 微信类型值
    private Integer timeOutStatus = 3;
    // 微信key
    private String key;
    // 微信type
    private String type;

    public ThirtyDay(Long patientId, String key, String type) {
        super();
        this.patientId = patientId;
        this.key = key;
        this.type = type;
    }

    public Long getPatientId() {
        return patientId;
    }

    public Integer getTimeOutStatus() {
        return timeOutStatus;
    }

    public String getKey() {
        return key;
    }

    public String getType() {
        return type;
    }

    @Override
    public String toString() {
        return "ThirtyDay [patientId=" + patientId + ", timeOutStatus=" + timeOutStatus + ", key=" + key + ", type=" + type + "]";
    }
}
