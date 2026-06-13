package com.naiterui.ehp.bs.recommend.vo.medicine.safe;

import java.io.Serializable;
import java.util.List;
import java.util.Optional;

import io.swagger.annotations.ApiModelProperty;


/**
 * 调用安全用药接口的参数对象
 * @author wanglin 
 * @since 1.0.0
 */
public class RecomSafeParamVO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -6060029749020523334L;


    /**
     * 患者ID
     */
    @ApiModelProperty(value = "患者ID")
    private Long patientId;

    /**
     * 患者年龄
     */
    @ApiModelProperty(value = "患者年龄")
    private Integer patientAge;

    /** 患者年龄单位 */
    @ApiModelProperty(value = "患者年龄单位[周、个月、岁]")
    private String patientAgeUnit;

    /**
     * 患者性别
     */
    @ApiModelProperty(value = "患者性别")
    private Integer patientGender;

    /**
     * 临床诊断字段：<code>diagnosis</code>
     */
    @ApiModelProperty(value = "诊断信息列表")
    private List<String> diagnosis;

    /**
     * 药品skuId列表
     */
    @ApiModelProperty(value = "药品skuId列表")
    private List<Long> skuIds;

    /**
     * 推荐用药明细， 取代skuIds——by gongbaoqiang 2018-10-16
     */
    @ApiModelProperty(value = "推荐用药明细——【医生端V3.4.0-by gongbaoqiang】")
    private List<RecomSafeItemParamVO> recomSafeItems;
    
    /** 患者主诉 */
    @ApiModelProperty(value = "患者主诉")
    private String mainComplaint;
    
    /** 现病史 */
    @ApiModelProperty(value = "现病史")
    private String presentDisease;

 

    public String getPresentDisease() {
        return presentDisease;
    }

    public void setPresentDisease(String presentDisease) {
        this.presentDisease = presentDisease;
    }

    public String getMainComplaint() {
        return mainComplaint;
    }

    public void setMainComplaint(String mainComplaint) {
        this.mainComplaint = Optional.ofNullable(mainComplaint).orElse("");
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }


    public Integer getPatientAge() {
        return patientAge;
    }

    public void setPatientAge(Integer patientAge) {
        this.patientAge = patientAge;
    }

    public Integer getPatientGender() {
        return patientGender;
    }

    public void setPatientGender(Integer patientGender) {
        this.patientGender = patientGender;
    }


    public List<String> getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnosis(List<String> diagnosis) {
        this.diagnosis = diagnosis;
    }


    public List<Long> getSkuIds() {
        return skuIds;
    }

    public void setSkuIds(List<Long> skuIds) {
        this.skuIds = skuIds;
    }

    public String getPatientAgeUnit() {
        return patientAgeUnit;
    }

    public void setPatientAgeUnit(String patientAgeUnit) {
        this.patientAgeUnit = patientAgeUnit;
    }

    public List<RecomSafeItemParamVO> getRecomSafeItems() {
        return recomSafeItems;
    }

    public void setRecomSafeItems(List<RecomSafeItemParamVO> recomSafeItems) {
        this.recomSafeItems = recomSafeItems;
    }

    @Override
    public String toString() {
        return String.format("RecomSafeParamVO [patientId=%s, patientAge=%s, patientAgeUnit=%s, patientGender=%s, diagnosis=%s, skuIds=%s, recomSafeItems=%s, mainComplaint=%s, presentDisease=%s]",
                             patientId, patientAge, patientAgeUnit, patientGender, diagnosis, skuIds, recomSafeItems, mainComplaint, presentDisease);
    }

    

   

   



    

}
