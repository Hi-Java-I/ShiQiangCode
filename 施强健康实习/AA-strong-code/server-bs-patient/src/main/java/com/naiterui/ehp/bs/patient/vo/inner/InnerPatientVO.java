/**
 * 
 */
package com.naiterui.ehp.bs.patient.vo.inner;

/**
 * 患者内部传输DTO
 * @author guoyongxiang
 * @since 2.11.0
 */
public class InnerPatientVO {

    /** 患者ID */
    private Long id;
    /** 患者openId */
    private String openId;
    /** 患者上级医生 */
    private Long recomDoctor;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOpenId() {
        return openId;
    }

    public void setOpenId(String openId) {
        this.openId = openId;
    }

    public Long getRecomDoctor() {
        return recomDoctor;
    }

    public void setRecomDoctor(Long recomDoctor) {
        this.recomDoctor = recomDoctor;
    }

}
