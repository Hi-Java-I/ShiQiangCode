package com.naiterui.ehp.bs.doctor.vo.inner;

import java.io.Serializable;

/**
 * b2c传参(医生--是否诊所--医生区域)
 * @author lichaopi
 */
public class DoctorLabelTypeAreaVO implements Serializable {
    /**
     * 
     */
    private static final long serialVersionUID = 1L;
    /**
     * 医生id
     */
    private Long doctorId;
    /**
     * 是否诊所标签(1:有,0:无)
     */
    private Integer clinic;
    /**
     * 医生区域id
     */
    private Integer areaId;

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

    public Integer getClinic() {
        return clinic;
    }

    public void setClinic(Integer clinic) {
        this.clinic = clinic;
    }

}
