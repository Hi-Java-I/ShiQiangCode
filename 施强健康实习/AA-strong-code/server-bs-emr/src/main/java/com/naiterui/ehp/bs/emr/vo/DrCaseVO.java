package com.naiterui.ehp.bs.emr.vo;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.builder.ToStringBuilder;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bs.emr.vo.scale.DoctorScaleVO;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

@ApiModel(value = "DrCaseVO", description = "医生填写病历VO")
public class DrCaseVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "医生id")
    @JsonInclude(Include.NON_NULL)
    private Long doctorId;// 医生id

    @ApiModelProperty(value = "医生姓名")
    @JsonInclude(Include.NON_NULL)
    private String doctorName;// 医生姓名

    @ApiModelProperty(value = "医生姓名")
    @JsonInclude(Include.NON_NULL)
    private String department;// 科室

    @ApiModelProperty(value = "医院名称")
    @JsonInclude(Include.NON_NULL)
    private String hospitalName;// 医院名称

    @ApiModelProperty(value = "患者id")
    @JsonInclude(Include.NON_NULL)
    private Long patientId;// 患者id

    @ApiModelProperty(value = "患者姓名")
    @JsonInclude(Include.NON_NULL)
    private String name;// 患者姓名

    @ApiModelProperty(value = "患者性别0女1男")
    @JsonInclude(Include.NON_NULL)
    private Integer gender;   // 0女1男

    @ApiModelProperty(value = "年龄")
    @JsonInclude(Include.NON_NULL)
    private Integer age; // 年龄

    @ApiModelProperty(value = "年龄单位:岁，月，周")
    @JsonInclude(Include.NON_NULL)
    private String ageUnit; // 年龄单位:岁，月，周

    @ApiModelProperty(value = "主诉")
    @JsonInclude(Include.NON_NULL)
    private String mainComplaint; // 主诉

    @ApiModelProperty(value = "现病史")
    @JsonInclude(Include.NON_NULL)
    private String presentDisease;// 现病史

    @ApiModelProperty(value = "既往史")
    @JsonInclude(Include.NON_NULL)
    private String pastHistory;// 既往史

    @ApiModelProperty(value = "体温")
    @JsonInclude(Include.NON_NULL)
    private String temperature;// 体温

    @ApiModelProperty(value = "体重")
    @JsonInclude(Include.NON_NULL)
    private String weight;// 体重

    @ApiModelProperty(value = "心率")
    @JsonInclude(Include.NON_NULL)
    private Integer heartRete;// 心率

    @ApiModelProperty(value = "收缩压")
    @JsonInclude(Include.NON_NULL)
    private Integer systolic;// 收缩压

    @ApiModelProperty(value = "舒张压")
    @JsonInclude(Include.NON_NULL)
    private Integer diastole;// 舒张压

    @ApiModelProperty(value = "更多检查结果")
    @JsonInclude(Include.NON_NULL)
    private String moreExamin;// 更多检查结果

    @ApiModelProperty(value = "其它检查的alt")
    @JsonInclude(Include.NON_NULL)
    private Integer alt;

    @ApiModelProperty(value = "其它检查的ast")
    @JsonInclude(Include.NON_NULL)
    private Integer ast;

    @ApiModelProperty(value = "其它检查的hbvDna")
    @JsonInclude(Include.NON_NULL)
    private String hbvDna;

    @ApiModelProperty(value = "诊断（英文逗号隔开） 要删除")
    @JsonInclude(Include.NON_NULL)
    private String diagnosis;// 诊断（逗号隔开）

    @ApiModelProperty(value = "诊断列表")
    @JsonInclude(Include.NON_NULL)
    private List<String> diagnosisList;

    @ApiModelProperty(value = "诊断列表,智能处方优化迭代新增了备注，所以新增了一个字段")
    @JsonInclude(Include.NON_NULL)
    private List<DiagnosisRecomVO> diagnosisInfoList;

    @ApiModelProperty(value = "医嘱小结")
    @JsonInclude(Include.NON_NULL)
    private String doctorOrder;// 医嘱小结

    @ApiModelProperty(value = "是否有复诊时间（1有，2无）")
    @JsonInclude(Include.NON_NULL)
    private Integer revisitFalg;// 是否有复诊时间（1有，2无）

    @ApiModelProperty(value = "几天后复诊")
    @JsonInclude(Include.NON_NULL)
    private Integer revisitNumber;// 几天后复诊

    @ApiModelProperty(value = "复诊时间单位(天，周，月)")
    @JsonInclude(Include.NON_NULL)
    private String revisitDateUnit;// 复诊时间单位(天，周，月)

    @ApiModelProperty(value = "图片列表")
    @JsonInclude(Include.NON_NULL)
    private List<ImgFileVO> imgList;// 图片列表

    @ApiModelProperty(value = "模板类型1:通用模板,2:肝病模板")
    @JsonInclude(Include.NON_NULL)
    private Integer templateType;// 模板类型1:通用模板,2:肝病模板

    @ApiModelProperty(value = "6:本人")
    @JsonInclude(Include.NON_NULL)
    private Integer member;// 6:本人

    @ApiModelProperty(value = "创建时间（yyyy-MM-dd hh:mm）")
    @JsonInclude(Include.NON_NULL)
    private String createDate;// 创建时间"

    @ApiModelProperty(value = "创建时间戳")
    @JsonInclude(Include.NON_NULL)
    private Long createAt;// 创建时间

    @ApiModelProperty(value = "处方对象")
    @JsonInclude(Include.NON_NULL)
    private RecordPrescriptionVO prescriptionVO;

    @ApiModelProperty(value = "0：父亲；1：母亲；2：兄弟姐妹；3：子女；4：丈夫；5：妻子；6：本人；7：其他家庭成员")
    @JsonInclude(Include.NON_NULL)
    private Integer relation;// 0：父亲；1：母亲；2：兄弟姐妹；3：子女；4：丈夫；5：妻子；6：本人；7：其他家庭成员

    @ApiModelProperty(value = "病历作废状态 0：正常 1：作废")
    private Integer invalid;

    @ApiModelProperty(value = "病历作废时间")
    @JsonFormat(pattern = DateUtil.DATE_TIME)
    private Date invalidTime;

    @ApiModelProperty(value = "模板id")
    @JsonInclude(Include.NON_NULL)
    private Long templateId;

    @ApiModelProperty(value = "模板名称")
    @JsonInclude(Include.NON_NULL)
    private String templateName;

    @ApiModelProperty(value = "医生填写量表")
    @JsonInclude(Include.NON_NULL)
    private DoctorScaleVO doctorScaleVO;

    @ApiModelProperty(value = "标准诊断列表")
    @JsonInclude(Include.NON_NULL)
    private List<String> standardDiagList;

    @ApiModelProperty(value = "诊断提示语")
    @JsonInclude(Include.NON_NULL)
    private String diagnoseDeleteTip;
    public DrCaseVO() {

    }

    public List<DiagnosisRecomVO> getDiagnosisInfoList() {
        return diagnosisInfoList;
    }

    public void setDiagnosisInfoList(List<DiagnosisRecomVO> diagnosisInfoList) {
        this.diagnosisInfoList = diagnosisInfoList;
    }

    public Long getDoctorId() {
        return this.doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public String getDoctorName() {
        return this.doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public String getDepartment() {
        return this.department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getHospitalName() {
        return this.hospitalName;
    }

    public void setHospitalName(String hospitalName) {
        this.hospitalName = hospitalName;
    }

    public Long getPatientId() {
        return this.patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getGender() {
        return this.gender;
    }

    public void setGender(Integer gender) {
        this.gender = gender;
    }

    public Integer getMember() {
        return this.member;
    }

    public void setMember(Integer member) {
        this.member = member;
    }

    public Integer getAge() {
        return this.age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public String getAgeUnit() {
        return this.ageUnit;
    }

    public void setAgeUnit(String ageUnit) {
        this.ageUnit = ageUnit;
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

    public String getMoreExamin() {
        return this.moreExamin;
    }

    public void setMoreExamin(String moreExamin) {
        this.moreExamin = moreExamin;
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

    public String getCreateDate() {
        return this.createDate;
    }

    public void setCreateDate(String createDate) {
        this.createDate = createDate;
    }

    public Long getCreateAt() {
        return this.createAt;
    }

    public void setCreateAt(Long createAt) {
        this.createAt = createAt;
    }

    public String getTemperature() {
        return this.temperature;
    }

    public void setTemperature(String temperature) {
        this.temperature = temperature;
    }

    public String getWeight() {
        return this.weight;
    }

    public void setWeight(String weight) {
        this.weight = weight;
    }

    public RecordPrescriptionVO getPrescriptionVO() {
        return this.prescriptionVO;
    }

    public void setPrescriptionVO(RecordPrescriptionVO prescriptionVO) {
        this.prescriptionVO = prescriptionVO;
    }

    public List<String> getDiagnosisList() {
        return this.diagnosisList;
    }

    public void setDiagnosisList(List<String> diagnosisList) {
        this.diagnosisList = diagnosisList;
    }

    public Integer getRelation() {
        return this.relation;
    }

    public void setRelation(Integer relation) {
        this.relation = relation;
    }

    public Integer getInvalid() {
        return this.invalid;
    }

    public void setInvalid(Integer invalid) {
        this.invalid = invalid;
    }

    public Date getInvalidTime() {
        return this.invalidTime;
    }

    public void setInvalidTime(Date invalidTime) {
        this.invalidTime = invalidTime;
    }

    public Long getTemplateId() {
        return this.templateId;
    }

    public void setTemplateId(Long templateId) {
        this.templateId = templateId;
    }

    public DoctorScaleVO getDoctorScaleVO() {
        return this.doctorScaleVO;
    }

    public void setDoctorScaleVO(DoctorScaleVO doctorScaleVO) {
        this.doctorScaleVO = doctorScaleVO;
    }

    public String getTemplateName() {
        return this.templateName;
    }

    public void setTemplateName(String templateName) {
        this.templateName = templateName;
    }

    public List<String> getStandardDiagList() {
        return this.standardDiagList;
    }

    public void setStandardDiagList(List<String> standardDiagList) {
        this.standardDiagList = standardDiagList;
    }

    public String getDiagnoseDeleteTip() {
        return this.diagnoseDeleteTip;
    }

    public void setDiagnoseDeleteTip(String diagnoseDeleteTip) {
        this.diagnoseDeleteTip = diagnoseDeleteTip;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }

}
