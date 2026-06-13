package com.naiterui.ehp.bs.doctor.vo;

import java.io.Serializable;

/**
 * 医生自定义价-医生城市信息VO
 * @author fanjd
 * @since 1.0.0
 */
public class DoctorCityVO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 4178393622760079204L;
    /*
     * 医生ID
     */
    private Long doctorId;
    /*
     * 医院id
     */
    private Integer hospitalId;
    /*
     * 自定义医院城市ID
     */
    private Integer customCityId;
    /*
     * 医院城市id
     */
    private Integer cityId;

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public Integer getHospitalId() {
        return hospitalId;
    }

    public void setHospitalId(Integer hospitalId) {
        this.hospitalId = hospitalId;
    }

    public Integer getCustomCityId() {
        return customCityId;
    }

    public void setCustomCityId(Integer customCityId) {
        this.customCityId = customCityId;
    }

    public Integer getCityId() {
        return cityId;
    }

    public void setCityId(Integer cityId) {
        this.cityId = cityId;
    }

    @Override
    public String toString() {
        return "DoctorCityVO [doctorId=" + doctorId + ", hospitalId=" + hospitalId + ", customCityId=" + customCityId + ", cityId=" + cityId + "]";
    }

}
