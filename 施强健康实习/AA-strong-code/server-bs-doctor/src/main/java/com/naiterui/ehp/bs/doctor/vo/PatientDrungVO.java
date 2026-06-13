package com.naiterui.ehp.bs.doctor.vo;

import java.io.Serializable;

import io.swagger.annotations.ApiModelProperty;

/**
 * 患者用药VO
 * @author YongYang
 * @since 1.0.0
 */
public class PatientDrungVO implements Serializable {
    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -1490623998324724113L;
    @ApiModelProperty(value = "患者id")
    private Long patientId;
    @ApiModelProperty(value = "患者姓名")
    private String patientName;
    @ApiModelProperty(value = "患者头像")
    private String headUrl;
    @ApiModelProperty(value = "推荐id")
    private Long recommandId;
    @ApiModelProperty(value = "推荐日期")
    private Long recommandTime;
    @ApiModelProperty(value = "药品名称")
    private String medicationName;
    @ApiModelProperty(value = "药品规格")
    private String spec;
    @ApiModelProperty(value = "结束天数")
    private int endDay;
    @ApiModelProperty(value = "病历id")
    private String recordId;

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public Long getRecommandId() {
        return recommandId;
    }

    public void setRecommandId(Long recommandId) {
        this.recommandId = recommandId;
    }

    public Long getRecommandTime() {
        return recommandTime;
    }

    public void setRecommandTime(Long recommandTime) {
        this.recommandTime = recommandTime;
    }

    public String getMedicationName() {
        return medicationName;
    }

    public void setMedicationName(String medicationName) {
        this.medicationName = medicationName;
    }

    public String getSpec() {
        return spec;
    }

    public void setSpec(String spec) {
        this.spec = spec;
    }

    public int getEndDay() {
        return endDay;
    }

    public void setEndDay(int endDay) {
        this.endDay = endDay;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public String getHeadUrl() {
        return headUrl;
    }

    public void setHeadUrl(String headUrl) {
        this.headUrl = headUrl;
    }

    public String getRecordId() {
        return recordId;
    }

    public void setRecordId(String recordId) {
        this.recordId = recordId;
    }

    @Override
    public String toString() {
        return "PatientDrungVO [patientId=" + patientId + ", patientName=" + patientName + ", headUrl=" + headUrl + ", recommandId=" + recommandId
                + ", recommandTime=" + recommandTime + ", medicationName=" + medicationName + ", spec=" + spec + ", endDay=" + endDay + "]";
    }

}
