package com.naiterui.ehp.bs.emr.vo.patient;

import java.util.Date;
import java.util.List;

import com.naiterui.ehp.bp.bo.emr.params.DiagnosisRecomBO;
import org.apache.commons.lang3.builder.ToStringBuilder;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bs.emr.vo.ImgFileVO;
import com.naiterui.ehp.bs.emr.vo.scale.DoctorScaleVO;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @author wangzehao
 */
@ApiModel(value = "DoctorMedicalRecordVO", description = "医生推送病例VO")
public class DoctorMedicalRecordVO {

    @ApiModelProperty(value = "推荐ID")
    private Long recommendId;

    @ApiModelProperty(value = "主诉")
    private String mainComplaint;

    @ApiModelProperty(value = "现病史")
    private String presentDisease;

    @ApiModelProperty(value = "既往史")
    private String pastHistory;

    @ApiModelProperty(value = "体温")
    private Double temperature;

    @ApiModelProperty(value = "体重")
    private Double weight;

    @ApiModelProperty(value = "心率")
    private Integer heartRete;

    @ApiModelProperty(value = "收缩压")
    private Integer systolic;

    @ApiModelProperty(value = "舒张压")
    private Integer diastole;

    @ApiModelProperty(value = "更多检查结果")
    private String moreExamine;

    @ApiModelProperty(value = "谷丙转氨酶alt")
    private Integer alt;

    @ApiModelProperty(value = "谷草转氨酶ast")
    private Integer ast;

    @ApiModelProperty(value = "HBV-DNA")
    private String hbvDna;

    @ApiModelProperty(value = "诊断（逗号隔开）")
    private String diagnosis;

    @ApiModelProperty(value = "医嘱小结")
    private String doctorOrder;

    @ApiModelProperty(value = "是否有复诊时间（1有，2无）")
    private Integer revisitFalg;

    @ApiModelProperty(value = "几天后复诊")
    private Integer revisitNumber;

    @ApiModelProperty(value = "复诊时间单位(天，周，月)")
    private String revisitDateUnit;

    @ApiModelProperty(value = "复诊时间")
    private Date revisitDate;

    @ApiModelProperty(value = "图片列表")
    private List<ImgFileVO> imgList;

    @ApiModelProperty(value = "模板类型1:通用模板,2:肝病模板")
    private Integer templateType;

    /**
     * 推荐作废 0：正常 1：作废
     */
    @ApiModelProperty(value = "推荐作废状态 0：正常 1：作废")
    private Integer prescriptionInvalid;

    /**
     * 病历作废 0：正常 1：作废
     */
    @ApiModelProperty(value = "病历作废状态 0：正常 1：作废")
    private Integer medicalRecordiInvalid;

    /**
     * 病历作废时间
     */
    @ApiModelProperty(value = "病历作废时间")
    @JsonFormat(pattern = DateUtil.DATE_TIME)
    private Date medicalRecordiInvalidTime;

    /**
     * 模板名称（目前量表需要）
     */
    @ApiModelProperty(value = "模板名称")
    private String templateName;

    /**
     * 诊断相关信息
     */
    private List<DiagnosisRecomBO> diagnosisInfoList;

    public List<DiagnosisRecomBO> getDiagnosisInfoList() {
        return diagnosisInfoList;
    }

    public void setDiagnosisInfoList(List<DiagnosisRecomBO> diagnosisInfoList) {
        this.diagnosisInfoList = diagnosisInfoList;
    }

    @ApiModelProperty(value = "医生填写量表")
    private DoctorScaleVO doctorScaleVO;



    public Long getRecommendId() {
        return this.recommendId;
    }

    public void setRecommendId(Long recommendId) {
        this.recommendId = recommendId;
    }

    public String getMainComplaint() {
        return this.mainComplaint;
    }

    public void setMainComplaint(String mainComplaint) {
        this.mainComplaint = mainComplaint;
    }

    public String getPresentDisease() {
        return this.presentDisease;
    }

    public void setPresentDisease(String presentDisease) {
        this.presentDisease = presentDisease;
    }

    public String getPastHistory() {
        return this.pastHistory;
    }

    public void setPastHistory(String pastHistory) {
        this.pastHistory = pastHistory;
    }

    public Double getTemperature() {
        return this.temperature;
    }

    public void setTemperature(Double temperature) {
        this.temperature = temperature;
    }

    public Double getWeight() {
        return this.weight;
    }

    public void setWeight(Double weight) {
        this.weight = weight;
    }

    public Integer getHeartRete() {
        return this.heartRete;
    }

    public void setHeartRete(Integer heartRete) {
        this.heartRete = heartRete;
    }

    public Integer getSystolic() {
        return this.systolic;
    }

    public void setSystolic(Integer systolic) {
        this.systolic = systolic;
    }

    public Integer getDiastole() {
        return this.diastole;
    }

    public void setDiastole(Integer diastole) {
        this.diastole = diastole;
    }

    public String getMoreExamine() {
        return this.moreExamine;
    }

    public void setMoreExamine(String moreExamine) {
        this.moreExamine = moreExamine;
    }

    public Integer getAlt() {
        return this.alt;
    }

    public void setAlt(Integer alt) {
        this.alt = alt;
    }

    public Integer getAst() {
        return this.ast;
    }

    public void setAst(Integer ast) {
        this.ast = ast;
    }

    public String getHbvDna() {
        return this.hbvDna;
    }

    public void setHbvDna(String hbvDna) {
        this.hbvDna = hbvDna;
    }

    public String getDiagnosis() {
        return this.diagnosis;
    }

    public void setDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis;
    }

    public String getDoctorOrder() {
        return this.doctorOrder;
    }

    public void setDoctorOrder(String doctorOrder) {
        this.doctorOrder = doctorOrder;
    }

    public Integer getRevisitFalg() {
        return this.revisitFalg;
    }

    public void setRevisitFalg(Integer revisitFalg) {
        this.revisitFalg = revisitFalg;
    }

    public Integer getRevisitNumber() {
        return this.revisitNumber;
    }

    public void setRevisitNumber(Integer revisitNumber) {
        this.revisitNumber = revisitNumber;
    }

    public String getRevisitDateUnit() {
        return this.revisitDateUnit;
    }

    public void setRevisitDateUnit(String revisitDateUnit) {
        this.revisitDateUnit = revisitDateUnit;
    }

    public Date getRevisitDate() {
        return this.revisitDate;
    }

    public void setRevisitDate(Date revisitDate) {
        this.revisitDate = revisitDate;
    }

    public List<ImgFileVO> getImgList() {
        return this.imgList;
    }

    public void setImgList(List<ImgFileVO> imgList) {
        this.imgList = imgList;
    }

    public Integer getTemplateType() {
        return this.templateType;
    }

    public void setTemplateType(Integer templateType) {
        this.templateType = templateType;
    }

    public Integer getPrescriptionInvalid() {
        return this.prescriptionInvalid;
    }

    public void setPrescriptionInvalid(Integer prescriptionInvalid) {
        this.prescriptionInvalid = prescriptionInvalid;
    }

    public Integer getMedicalRecordiInvalid() {
        return this.medicalRecordiInvalid;
    }

    public void setMedicalRecordiInvalid(Integer medicalRecordiInvalid) {
        this.medicalRecordiInvalid = medicalRecordiInvalid;
    }

    public Date getMedicalRecordiInvalidTime() {
        return this.medicalRecordiInvalidTime;
    }

    public void setMedicalRecordiInvalidTime(Date medicalRecordiInvalidTime) {
        this.medicalRecordiInvalidTime = medicalRecordiInvalidTime;
    }

    public String getTemplateName() {
        return this.templateName;
    }

    public void setTemplateName(String templateName) {
        this.templateName = templateName;
    }

    public DoctorScaleVO getDoctorScaleVO() {
        return this.doctorScaleVO;
    }

    public void setDoctorScaleVO(DoctorScaleVO doctorScaleVO) {
        this.doctorScaleVO = doctorScaleVO;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }

}
