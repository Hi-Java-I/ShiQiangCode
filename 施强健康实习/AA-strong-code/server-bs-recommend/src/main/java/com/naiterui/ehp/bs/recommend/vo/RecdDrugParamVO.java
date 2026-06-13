package com.naiterui.ehp.bs.recommend.vo;

import java.io.Serializable;
import java.util.List;

/**
 * 调用推荐用药接口的参数对象
 * <P>File name : RecommandDrugParamVO.java </P>
 * <P>Author : zhouyanxin </P>
 * <P>Date : 2015年6月27日 </P>
 */
public class RecdDrugParamVO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -7453231598938252359L;

    /**
     * 患者ID
     */
    private Long patientId;

    /**
     * 医生ID
     */
    private Long doctorId;

    /**
     * 时间戳 用于避免重发
     */
    private Long timestamp;

    /**
     * 用药推荐有效期
     */
    private Long expiration;

    /**
     * 【推荐】推荐用药类型 1:普通推荐,2:求药推荐,3系统推荐
     */
    private Integer type;

    /**
     * 【推荐】求药ID
     */
    private Long requireId;

    /**
     * 临床诊断字段：<code>diagnosis</code>
     */
    private String diagnosis;

    /**
     * 推荐的药品明细
     */
    private List<RecdDrugItemParamVO> items;

    /**
     * @return Integer 取得域 type 的方法。
     */
    public Integer getType() {
        return type;
    }

    /**
     * @param type 对域 type 的设置方法.
     */
    public void setType(Integer type) {
        this.type = type;
    }

    /**
     * @return Long 取得域 requireId 的方法。
     */
    public Long getRequireId() {
        return requireId;
    }

    /**
     * @param requireId 对域 requireId 的设置方法.
     */
    public void setRequireId(Long requireId) {
        this.requireId = requireId;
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
     * @return Long 取得域 expiration 的方法。
     */
    public Long getExpiration() {
        return expiration;
    }

    /**
     * @param expiration 对域 expiration 的设置方法.
     */
    public void setExpiration(Long expiration) {
        this.expiration = expiration;
    }

    /**
     * @return List<RecdDrugItemParamVO> 取得域 items 的方法。
     */
    public List<RecdDrugItemParamVO> getItems() {
        return items;
    }

    /**
     * @param items 对域 items 的设置方法.
     */
    public void setItems(List<RecdDrugItemParamVO> items) {
        this.items = items;
    }

    /**
     * @return Long 取得域 timestamp 的方法。
     */
    public Long getTimestamp() {
        return timestamp;
    }

    /**
     * @param timestamp 对域 timestamp 的设置方法.
     */
    public void setTimestamp(Long timestamp) {
        this.timestamp = timestamp;
    }

    /**
     * @return String 取得域 diagnosis 的方法。
     */
    public String getDiagnosis() {
        return diagnosis;
    }

    /**
     * @param diagnosis 对域 diagnosis 的设置方法.
     */
    public void setDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis;
    }
}
