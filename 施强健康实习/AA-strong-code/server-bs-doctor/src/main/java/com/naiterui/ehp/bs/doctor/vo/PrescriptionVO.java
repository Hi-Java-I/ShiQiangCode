package com.naiterui.ehp.bs.doctor.vo;

import java.util.Date;
import java.util.List;

/**
 * 处方单信息VO
 * <P>File name : RecommandDrugVO.java </P>
 * <P>Author : NTR.Amber </P>
 * <P>Date : 2015年8月12日 </P>
 */
public class PrescriptionVO {
    /**
     * 医生id：<code>doctorId</code>
     */
    private Long doctorId;
    /**
     * 推荐id：<code>doctorId</code>
     */
    private Long recomId;
    /**
     * 城市id：<code>cityId</code>
     */
    private Integer areaId;
    /**
     * 推荐时间：<code>recomTime</code>
     */
    private String recomTime;
    /**
     * 推荐用药医生所属部门：<code>department</code>
     */
    private String department;
    /**
     * 医生姓名：<code>name</code>
     */
    private String doctorName;

    /**
     * 推荐类型
     */
    private Integer recomType;

    /**
     * 推荐截至有效期
     */
    private Date expireTime;
    /**
     * 处方笺临床诊断：<code>diagnosis</code>
     */
    private String diagnosis;
    /**
     * 患者id：<code>patientId</code>
     */
    private Long patientId;
    /**
     * 推荐药品信息：<code>products</code>
     */
    private List<PrescriptionItemVO> products;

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

    public Integer getAreaId() {
        return areaId;
    }

    /**
     * @param areaId 对域 areaId 的设置方法.
     */
    public void setAreaId(Integer areaId) {
        this.areaId = areaId;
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
     * @return Integer 取得域 recomType 的方法。
     */
    public Integer getRecomType() {
        return recomType;
    }

    /**
     * @param recomType 对域 recomType 的设置方法.
     */
    public void setRecomType(Integer recomType) {
        this.recomType = recomType;
    }

    /**
     * @return Date 取得域 expireTime 的方法。
     */
    public Date getExpireTime() {
        return expireTime;
    }

    /**
     * @param expireTime 对域 expireTime 的设置方法.
     */
    public void setExpireTime(Date expireTime) {
        this.expireTime = expireTime;
    }

    /**
     * @return String 取得域 department 的方法。
     */
    public String getDepartment() {
        return department;
    }

    /**
     * @param department 对域 department 的设置方法.
     */
    public void setDepartment(String department) {
        this.department = department;
    }

    /**
     * @return List<RecommandDrugItemVO> 取得域 products 的方法。
     */
    public List<PrescriptionItemVO> getProducts() {
        return products;
    }

    /**
     * @param products 对域 products 的设置方法.
     */
    public void setProducts(List<PrescriptionItemVO> products) {
        this.products = products;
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
    public void setDoctorName(String name) {
        this.doctorName = name;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }
}
