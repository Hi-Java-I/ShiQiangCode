package com.naiterui.ehp.bs.recommend.vo.examine;

import java.util.List;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import com.naiterui.ehp.bs.recommend.util.IValidate;
import com.naiterui.ehp.bs.recommend.vo.diagnosis.DiagnosisVO;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 检查申请推荐信息
 *
 * @author mudou
 * @since 2.12.0
 */
@ApiModel(value = "检查申请推荐信息", description = "检查申请推荐信息")
public class ExamineRecomParamVO implements IValidate {

    /**
     * 患者ID
     */
    @ApiModelProperty(value = "患者ID", required = true, example = "123")
    private Long patientId;

    /**
     * 患者姓名
     */
    @ApiModelProperty(value = "患者姓名", required = true, example = "患者")
    private String patientName;

    /**
     * 患者年龄
     */
    @ApiModelProperty(value = "患者年龄", required = true, example = "24")
    private Integer patientAge;

    /**
     * 患者年龄单位
     */
    @ApiModelProperty(value = "患者年龄单位[周、个月、岁]")
    private String patientAgeUnit;

    /**
     * 患者性别
     */
    @ApiModelProperty(value = "患者性别(0.女 1.男)", required = true, example = "1")
    private Integer patientGender;

    /**
     * 时间戳 用于避免重发
     */
    @ApiModelProperty(value = "请求时间戳,避免重发", required = true, example = "1508471654000")
    private Long timestamp;

    /**
     * 既往病史：<code>anamnesis</code>
     */
    @ApiModelProperty(value = "既往病史", required = true, example = "无")
    private String anamnesis;

    /**
     * 病例及体征：<code>symptoms</code>
     */
    @ApiModelProperty(value = "病例及体征", required = true, example = "说话不利索")
    private String symptoms;

    /**
     * 相关检查结果：<code>relatedExamine</code>
     */
    @ApiModelProperty(value = "相关检查结果", required = true, example = "无")
    private String relatedExamine;

    /**
     * 临床诊断：<code>diagnosis</code>
     */
    @ApiModelProperty(value = "诊断信息列表", required = true)
    private List<DiagnosisVO> diagnosis;

    /**
     * 字段或域定义：<code>examineItems</code>
     */
    @ApiModelProperty(value = "检查项详情", required = true)
    private List<ExamineRecomItemVO> examineItem;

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

    public Long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Long timestamp) {
        this.timestamp = timestamp;
    }

    public String getAnamnesis() {
        return anamnesis;
    }

    public void setAnamnesis(String anamnesis) {
        this.anamnesis = anamnesis;
    }

    public String getSymptoms() {
        return symptoms;
    }

    public void setSymptoms(String symptoms) {
        this.symptoms = symptoms;
    }

    public String getRelatedExamine() {
        return relatedExamine;
    }

    public void setRelatedExamine(String relatedExamine) {
        this.relatedExamine = relatedExamine;
    }

    public List<DiagnosisVO> getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnosis(List<DiagnosisVO> diagnosis) {
        this.diagnosis = diagnosis;
    }

    public List<ExamineRecomItemVO> getExamineItem() {
        return examineItem;
    }

    public void setExamineItem(List<ExamineRecomItemVO> examineItem) {
        this.examineItem = examineItem;
    }

    @Override
    public boolean validate() {
        return null != patientAge && null != patientGender && StringUtils.isNotBlank(patientName) && CollectionUtils.isNotEmpty(examineItem);
    }

    public String getPatientAgeUnit() {
        return patientAgeUnit;
    }

    public void setPatientAgeUnit(String patientAgeUnit) {
        this.patientAgeUnit = patientAgeUnit;
    }


    @Override
    public String toString() {
        return "ExamineRecomParamVO [patientId=" + patientId + ", patientName=" + patientName + ", patientAge=" + patientAge + ", patientAgeUnit="
                + patientAgeUnit + ", patientGender=" + patientGender + ", timestamp=" + timestamp + ", anamnesis=" + anamnesis + ", symptoms="
                + symptoms + ", relatedExamine=" + relatedExamine + ", diagnosis=" + diagnosis + ", examineItem=" + examineItem + "]";
    }

}
