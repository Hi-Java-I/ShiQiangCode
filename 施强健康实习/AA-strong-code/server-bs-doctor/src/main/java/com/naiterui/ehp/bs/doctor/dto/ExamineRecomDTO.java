package com.naiterui.ehp.bs.doctor.dto;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ExamineRecomDTO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 6276428248944154391L;

    /**
     * 主键：<code>id</code>
     */
    private Long id;
    /**
     * 医生ID：<code>doctorId</code>
     */
    private Long doctorId;
    /**
     * 患者ID：<code>patientId</code>
     */
    private Long patientId;

    /**
     * 患者姓名
     */
    private String patientName;

    /**
     * 患者性别：<code>patientGender</code>
     */
    private Integer patientGender;

    /**
     * 临床诊断信息：<code>diagnosis</code>
     */
    private String diagnosis;

    /**
     * 检查订单ID：<code>orderId</code>
     */
    private Long orderId;
    /**
     * 检查申请单编号：<code>serialNumber</code>
     */
    private String serialNumber;
    /**
     * 创建时间：<code>createdAt</code>
     */
    private Date createdAt;

    /**
     * 检查项详情：<code>item</code>
     */
    private List<ExamineRecomItemDTO> item;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public Integer getPatientGender() {
        return patientGender;
    }

    public void setPatientGender(Integer patientGender) {
        this.patientGender = patientGender;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public List<ExamineRecomItemDTO> getItem() {
        return item;
    }

    public void setItem(List<ExamineRecomItemDTO> item) {
        this.item = item;
    }

}
