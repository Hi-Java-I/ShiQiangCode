/**
 * 
 */
package com.naiterui.ehp.bs.doctor.vo;

/**
 * 患者图文消息收费VO
 * @author guoyongxiang
 * @since 2.7.0
 */
public class PatientMessageChargeVO {

    /**
     * 患者ID
     */
    private Long patientId;
    /**
     * 收费（单位分）
     */
    private Integer charge;

    public PatientMessageChargeVO() {
        super();
    }

    public PatientMessageChargeVO(Long patientId, Integer charge) {
        super();
        this.patientId = patientId;
        this.charge = charge;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public Integer getCharge() {
        return charge;
    }

    public void setCharge(Integer charge) {
        this.charge = charge;
    }

}
