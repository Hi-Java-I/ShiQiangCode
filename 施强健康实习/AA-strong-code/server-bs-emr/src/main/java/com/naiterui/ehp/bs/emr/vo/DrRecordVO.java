package com.naiterui.ehp.bs.emr.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.naiterui.ehp.bs.emr.vo.scale.PatientScaleVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.io.Serializable;

/**
 * 病历记录VO
 *
 * @author lichaopi
 * @since 1.0.0
 */
@ApiModel(value = "DrRecordVO", description = "病历记录VO")
public class DrRecordVO implements Serializable {

    private static final long serialVersionUID = 4671798523863537959L;
    @ApiModelProperty(value = "记录id")
    @JsonInclude(Include.NON_NULL)
    private String id;

    @ApiModelProperty(value = "医生id")
    @JsonInclude(Include.NON_NULL)
    private Long doctorId;// 医生id

    @ApiModelProperty(value = "医生姓名")
    @JsonInclude(Include.NON_NULL)
    private String doctorName;// 医生姓名

    @ApiModelProperty(value = "科室")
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

    @ApiModelProperty(value = "0:原诊疗记录,1:患者原病例,2:系统处方,3:患者发送病例,4:病历填写病历,5:带基本病情诊疗记录,6:带基本病情系统处方,7:医生带处方病历,8:线上诊室病历,9:患者填写量表")
    @JsonInclude(Include.NON_NULL)
    private Integer caseType;// 0:原诊疗记录,1:患者原病例,2:系统处方,3:患者发送病例,4:病历填写病历,5:带基本病情诊疗记录,6:带基本病情系统处方

    @ApiModelProperty(value = "0：父亲；1：母亲；2：兄弟姐妹；3：子女；4：丈夫；5：妻子；6：本人；7：其他家庭成员")
    @JsonInclude(Include.NON_NULL)
    private Integer relation;// 0：父亲；1：母亲；2：兄弟姐妹；3：子女；4：丈夫；5：妻子；6：本人；7：其他家庭成员

    @ApiModelProperty(value = "创建时间戳")
    @JsonInclude(Include.NON_NULL)
    private Long createAt;// 创建时间戳

    @ApiModelProperty(value = "其它信息")
    @JsonInclude(Include.NON_NULL)
    private Object mdicalRecordVO;

    /**
     * 是否显示作废按钮：0, 显示； 1， 不显示；
     */
    @ApiModelProperty(value = "是否显示作废按钮：0, 显示； 1， 不显示；")
    private Integer showInvalidBtn;

    @JsonInclude(Include.NON_NULL)
    @ApiModelProperty(value = "医生填写病历(只用于swagger显示)(castType=4或7或8时时是这种结构)")
    private DrCaseVO swaggerDrCaseVO;

    @JsonInclude(Include.NON_NULL)
    @ApiModelProperty(value = "患者发送病历(只用于swagger显示)(castType=3是这种结构)")
    private RecordPaitentCaseVO swaggerPaitentCaseVO;

    @JsonInclude(Include.NON_NULL)
    @ApiModelProperty(value = "原诊疗记录(只用于swagger显示)(castType=0或5时是这种结构)")
    private OldRecordVO swaggerOldRecordVO;

    @JsonInclude(Include.NON_NULL)
    @ApiModelProperty(value = "患者老病历(只用于swagger显示)(castType=1时是这种结构)")
    private PatientOldCaseVO swaggerPatientOldCaseVO;

    @JsonInclude(Include.NON_NULL)
    @ApiModelProperty(value = "系统处方(只用于swagger显示)(castType=2或6时是这种结构)")
    private RecordPrescriptionVO swaggerRecordPrescriptionVO;

    @JsonInclude(Include.NON_NULL)
    @ApiModelProperty(value = "患者填写是量表(只用于swagger显示)(castType=9时是这种结构)")
    private PatientScaleVO patientScaleVO;

    @ApiModelProperty(value = "是否中医病历（1是 0否）")
    private Integer chineseMedicine;

    @ApiModelProperty(value = "医院公章图片地址")
    private String hospitalSealUrl;

    @ApiModelProperty(value = "活动标签 0:无活动,1:临观活动")
    private Integer activityLabel = 0;
    
    public DrRecordVO() {

    }

    public Integer getChineseMedicine() {
        return chineseMedicine;
    }

    public void setChineseMedicine(Integer chineseMedicine) {
        this.chineseMedicine = chineseMedicine;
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

    public Integer getCaseType() {
        return this.caseType;
    }

    public void setCaseType(Integer caseType) {
        this.caseType = caseType;
    }

    public Integer getRelation() {
        return this.relation;
    }

    public void setRelation(Integer relation) {
        this.relation = relation;
    }

    public Object getMdicalRecordVO() {
        return this.mdicalRecordVO;
    }

    public void setMdicalRecordVO(Object mdicalRecordVO) {
        this.mdicalRecordVO = mdicalRecordVO;
    }

    public DrCaseVO getSwaggerDrCaseVO() {
        return this.swaggerDrCaseVO;
    }

    public void setSwaggerDrCaseVO(DrCaseVO swaggerDrCaseVO) {
        this.swaggerDrCaseVO = swaggerDrCaseVO;
    }

    public RecordPaitentCaseVO getSwaggerPaitentCaseVO() {
        return this.swaggerPaitentCaseVO;
    }

    public void setSwaggerPaitentCaseVO(RecordPaitentCaseVO swaggerPaitentCaseVO) {
        this.swaggerPaitentCaseVO = swaggerPaitentCaseVO;
    }

    public OldRecordVO getSwaggerOldRecordVO() {
        return this.swaggerOldRecordVO;
    }

    public void setSwaggerOldRecordVO(OldRecordVO swaggerOldRecordVO) {
        this.swaggerOldRecordVO = swaggerOldRecordVO;
    }

    public PatientOldCaseVO getSwaggerPatientOldCaseVO() {
        return this.swaggerPatientOldCaseVO;
    }

    public void setSwaggerPatientOldCaseVO(PatientOldCaseVO swaggerPatientOldCaseVO) {
        this.swaggerPatientOldCaseVO = swaggerPatientOldCaseVO;
    }

    public RecordPrescriptionVO getSwaggerRecordPrescriptionVO() {
        return this.swaggerRecordPrescriptionVO;
    }

    public void setSwaggerRecordPrescriptionVO(RecordPrescriptionVO swaggerRecordPrescriptionVO) {
        this.swaggerRecordPrescriptionVO = swaggerRecordPrescriptionVO;
    }

    public Long getCreateAt() {
        return this.createAt;
    }

    public void setCreateAt(Long createAt) {
        this.createAt = createAt;
    }

    public String getId() {
        return this.id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Integer getShowInvalidBtn() {
        return this.showInvalidBtn;
    }

    public void setShowInvalidBtn(Integer showInvalidBtn) {
        this.showInvalidBtn = showInvalidBtn;
    }

    public PatientScaleVO getPatientScaleVO() {
        return this.patientScaleVO;
    }

    public void setPatientScaleVO(PatientScaleVO patientScaleVO) {
        this.patientScaleVO = patientScaleVO;
    }

    public String getHospitalSealUrl() {
        return hospitalSealUrl;
    }

    public void setHospitalSealUrl(String hospitalSealUrl) {
        this.hospitalSealUrl = hospitalSealUrl;
    }

    public Integer getActivityLabel() {
        return activityLabel;
    }

    public void setActivityLabel(Integer activityLabel) {
        this.activityLabel = activityLabel;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
