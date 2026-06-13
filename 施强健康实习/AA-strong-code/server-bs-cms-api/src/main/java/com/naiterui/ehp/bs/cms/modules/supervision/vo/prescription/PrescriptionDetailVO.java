package com.naiterui.ehp.bs.cms.modules.supervision.vo.prescription;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 处方笺详情VO
 *
 * @version 2017年7月21日 by wangchuan
 * @Description
 */
@ApiModel(value = "PrescriptionDetailVO", description = "处方笺详情VO")
public class PrescriptionDetailVO implements Serializable{
    /**
     * 是否显示医生签章。0.不显示 1.显示
     */
    public static final Integer SHOW_SIGNATURE_FALSE = 0;
    /**
     * 是否显示医生签章。0.不显示 1.显示
     */
    public static final Integer SHOW_SIGNATURE_TRUE = 1;
    private static final long serialVersionUID = -3909862011818116473L;

    /**
     * 处方笺抬头
     */
    @ApiModelProperty(value = "处方笺抬头")
    private String title;

    /**
     * 处方笺编号
     */
    @ApiModelProperty(value = "处方笺编号")
    private String serialNumber;

    /**
     * 推荐时间
     */
    @ApiModelProperty(value = "推荐时间")
    private Long recomTime;

    /**
     * 患者姓名
     */
    @ApiModelProperty(value = "患者姓名")
    private String patientName;

    /**
     * 患者年龄
     */
    @ApiModelProperty(value = "患者年龄")
    private Integer patientAge;

    /**
     * 患者年龄单位
     */
    @ApiModelProperty(value = "患者年龄单位[周、个月、岁]")
    private String patientAgeUnit;

    /**
     * 患者性别：0.女 1.男
     */
    @ApiModelProperty(value = "患者性别：0.女 1.男")
    private Integer patientGender;

    /**
     * 诊断信息，多个诊断拼接
     */
    @ApiModelProperty(value = "诊断信息")
    private String diagnosis;

    /**
     * 推荐药品信息：<code>products</code>
     */
    @ApiModelProperty(value = "推荐药品信息")
    private List<PrescriptionItemVO> items;

    /**
     * 医生科室
     */
    @ApiModelProperty(value = "医生科室")
    private String departmentName;

    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    /**
     * 医生姓名
     */
    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    /**
     * 药师姓名
     */
    @ApiModelProperty(value = "药师姓名")
    private String pharmacistName;

    /**
     * 有效期描述
     */
    @ApiModelProperty(value = "有效期描述")
    private String expireDesc;

    /**
     * 慢性疾病提示
     */
    @ApiModelProperty(value = "慢性疾病提示")
    private String chronicDisease;

    /**
     * 医生审核时间
     */
    @ApiModelProperty(value = "医生审核时间")
    private Long doctorAuditTime;

    /**
     * 药师审核时间
     */
    @ApiModelProperty(value = "药师审核时间")
    private Long pharmacistAuditTime;

    /**
     * 是否显示医生签章。0.不显示 1.显示
     */
    @ApiModelProperty(value = "是否显示医生签章。0.不显示 1.显示")
    private Integer showDoctorSignature;

    /**
     * 是否显示药师签章。0.不显示 1.显示
     */
    @ApiModelProperty(value = "是否显示药师签章。0.不显示 1.显示")
    private Integer showPharmacistSignature;

    /**
     * 签章名
     */
    @ApiModelProperty(value = "签章名")
    private String signatureContent;

    /**
     * 是否已购买 ：0，否；1，是
     */
    // @JsonIgnore(true)
    @ApiModelProperty(value = "是否已购买 ：0，否；1，是[PT-2.14.0新增]")
    private Integer buy;
    /**
     * 是否已过有效期：0，否；1，是
     */
    // @JsonIgnore(true)
    @ApiModelProperty(value = "是否已过有效期：0，否；1，是[PT-2.14.0新增]")
    private Integer expire;

    /**
     * 是否可以购买：0，否；1，是
     */
    // @JsonIgnore(true)
    @ApiModelProperty(value = "是否可以购买：0，否；1，是[PT-2.14.0新增]")
    private Integer canBuy;

    /**
     * 推荐是否已作废
     */
    @ApiModelProperty(value = "是否已作废：0，未作废；1，已作废；【医生端-V3.4.0新增- by gongbaoqiang】")
    private Integer invalid;
    /**
     * 作废时间
     */
    @ApiModelProperty(value = "作废时间【医生端-V3.4.0新增- by gongbaoqiang】")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm")
    private Date invalidTime;
    /**
     * 核对发药人
     */
    @ApiModelProperty(value = "核对发药人【医生端-V3.4.0新增- by gongbaoqiang】")
    private String checkMedicationName;
    /**
     * 是否显示作废按钮
     */
    @ApiModelProperty(value = "是否显示作废按钮：0, 显示； 1， 不显示；【医生端-V3.4.0新增- by gongbaoqiang】")
    private Integer showInvalidBtn;

    /**
     * 医院公章图片地址
     */
    @ApiModelProperty(value = "医院公章图片地址【医生端-V3.4.0新增- by gongbaoqiang】")
    private String hospitalSealUrl;

    /**
     * 处方价格
     */
    @ApiModelProperty(value = "处方价格")
    private String totalPrice;

    /**
     * 推荐ID
     */
    @ApiModelProperty(value = "推荐ID")
    private Long recommendId;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    public Long getRecomTime() {
        return recomTime;
    }

    public void setRecomTime(Long recomTime) {
        this.recomTime = recomTime;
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

    public String getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public String getCheckMedicationName() {
        return checkMedicationName;
    }

    public void setCheckMedicationName(String checkMedicationName) {
        this.checkMedicationName = checkMedicationName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public String getPharmacistName() {
        return pharmacistName;
    }

    public void setPharmacistName(String pharmacistName) {
        this.pharmacistName = pharmacistName;
    }

    public String getExpireDesc() {
        return expireDesc;
    }

    public void setExpireDesc(String expireDesc) {
        this.expireDesc = expireDesc;
    }

    public String getChronicDisease() {
        return chronicDisease;
    }

    public void setChronicDisease(String chronicDisease) {
        this.chronicDisease = chronicDisease;
    }

    public Long getPharmacistAuditTime() {
        return pharmacistAuditTime;
    }

    public void setPharmacistAuditTime(Long pharmacistAuditTime) {
        this.pharmacistAuditTime = pharmacistAuditTime;
    }

    public Integer getShowDoctorSignature() {
        return showDoctorSignature;
    }

    public void setShowDoctorSignature(Integer showDoctorSignature) {
        this.showDoctorSignature = showDoctorSignature;
    }

    public Integer getShowPharmacistSignature() {
        return showPharmacistSignature;
    }

    public void setShowPharmacistSignature(Integer showPharmacistSignature) {
        this.showPharmacistSignature = showPharmacistSignature;
    }

    public List<PrescriptionItemVO> getItems() {
        return items;
    }

    public void setItems(List<PrescriptionItemVO> items) {
        this.items = items;
    }

    public String getSignatureContent() {
        return signatureContent;
    }

    public void setSignatureContent(String signatureContent) {
        this.signatureContent = signatureContent;
    }

    public Integer getPatientGender() {
        return patientGender;
    }

    public void setPatientGender(Integer patientGender) {
        this.patientGender = patientGender;
    }

    public Long getDoctorAuditTime() {
        return doctorAuditTime;
    }

    public void setDoctorAuditTime(Long doctorAuditTime) {
        this.doctorAuditTime = doctorAuditTime;
    }

    public Integer getBuy() {
        return buy;
    }

    public void setBuy(Integer buy) {
        this.buy = buy;
    }

    public Integer getExpire() {
        return expire;
    }

    public void setExpire(Integer expire) {
        this.expire = expire;
    }

    public Integer getCanBuy() {
        return canBuy;
    }

    public Integer getInvalid() {
        return invalid;
    }

    public void setInvalid(Integer invalid) {
        this.invalid = invalid;
    }

    public Date getInvalidTime() {
        return invalidTime;
    }

    public void setInvalidTime(Date invalidTime) {
        this.invalidTime = invalidTime;
    }

    public Integer getShowInvalidBtn() {
        return showInvalidBtn;
    }

    public void setShowInvalidBtn(Integer showInvalidBtn) {
        this.showInvalidBtn = showInvalidBtn;
    }

    public String getHospitalSealUrl() {
        return hospitalSealUrl;
    }

    public void setHospitalSealUrl(String hospitalSealUrl) {
        this.hospitalSealUrl = hospitalSealUrl;
    }

    public void setCanBuy(Integer canBuy) {
        this.canBuy = canBuy;
    }

    public String getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(String totalPrice) {
        this.totalPrice = totalPrice;
    }

    public Long getRecommendId() {
        return recommendId;
    }

    public void setRecommendId(Long recommendId) {
        this.recommendId = recommendId;
    }

    public String getPatientAgeUnit() {
        return patientAgeUnit;
    }

    public void setPatientAgeUnit(String patientAgeUnit) {
        this.patientAgeUnit = patientAgeUnit;
    }
}
