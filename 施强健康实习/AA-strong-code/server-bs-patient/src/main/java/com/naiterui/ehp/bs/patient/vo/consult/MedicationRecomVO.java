package com.naiterui.ehp.bs.patient.vo.consult;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 推荐用药VO
 * @author Amber
 * @since 1.0.0
 */
public class MedicationRecomVO implements Serializable {
    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 6163518887957397953L;
    /**
     * 推荐id：<code>recomId</code>
     */
    private Long recomId;
    /**
     * 医生id：<code>doctorId</code>
     */
    private Long doctorId;
    /**
     * 医生姓名：<code>doctorName</code>
     */
    private String doctorName;
    /**
     * 认证状态：医生认证状态（0：未认证，1：已认证，2：认证未通过，3：再次申请认证，4：未提交资料）<code>authStatus</code>
     */
    private Integer authStatus;
    /**
     * 推荐时间：<code>recomTime</code>
     */
    private String recomTime;
    /**
     * 患者id：<code>patientId</code>
     */
    private Long patientId;

    /**
     * 处方笺临床诊断
     */
    private String diagnosis;

    /**
     * 药品列表：<code>items</code>
     */
    private List<MedicationRecomItemVO> items = new ArrayList<MedicationRecomItemVO>();

    /**
     * @return Long 取得域 recomId 的方法。
     */
    public Long getRecomId() {
        return recomId;
    }

    /**
     * @param recomId 对域 recomId 的设置方法.
     */
    public void setRecomId(Long recomId) {
        this.recomId = recomId;
    }

    /**
     * @return Long 取得域 doctorId 的方法。
     */
    public Long getDoctorId() {
        return doctorId;
    }

    /**
     * @param doctorId 对域 doctorId 的设置方法.
     */
    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    /**
     * @return String 取得域 doctorName 的方法。
     */
    public String getDoctorName() {
        return doctorName;
    }

    /**
     * @param doctorName 对域 doctorName 的设置方法.
     */
    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    /**
     * @return String 取得域 recomTime 的方法。
     */
    public String getRecomTime() {
        return recomTime;
    }

    /**
     * @param recomTime 对域 recomTime 的设置方法.
     */
    public void setRecomTime(String recomTime) {
        this.recomTime = recomTime;
    }

    /**
     * @return Long 取得域 patientId 的方法。
     */
    public Long getPatientId() {
        return patientId;
    }

    /**
     * @param patientId 对域 patientId 的设置方法.
     */
    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    /**
     * @return List<MedicationRecomItemVO> 取得域 items 的方法。
     */
    public List<MedicationRecomItemVO> getItems() {
        return items;
    }

    /**
     * @param items 对域 items 的设置方法.
     */
    public void setItems(List<MedicationRecomItemVO> items) {
        this.items = items;
    }

    /**
     * @return Integer 取得域 authStatus 的方法。
     */
    public Integer getAuthStatus() {
        return authStatus;
    }

    /**
     * @param authStatus 对域 authStatus 的设置方法.
     */
    public void setAuthStatus(Integer authStatus) {
        this.authStatus = authStatus;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis;
    }

}
