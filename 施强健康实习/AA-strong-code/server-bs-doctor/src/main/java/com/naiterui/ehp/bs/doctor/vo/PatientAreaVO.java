package com.naiterui.ehp.bs.doctor.vo;

/**
 * 患者关注医生的区域VO
 * @author fanjd
 * @since 1.0.0
 */
public class PatientAreaVO implements java.io.Serializable {
    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -562564061249998091L;
    // 医生id
    private Long doctorId;
    // 医生所在区域id
    private Integer areaId;

    public PatientAreaVO() {

    }

    public PatientAreaVO(Long doctorId, Integer areaId) {
        super();
        this.doctorId = doctorId;
        this.areaId = areaId;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public Integer getAreaId() {
        return areaId;
    }

    public void setAreaId(Integer areaId) {
        this.areaId = areaId;
    }

    @Override
    public String toString() {
        return "PatientAreaVO [doctorId=" + doctorId + ", areaId=" + areaId + "]";
    }
}