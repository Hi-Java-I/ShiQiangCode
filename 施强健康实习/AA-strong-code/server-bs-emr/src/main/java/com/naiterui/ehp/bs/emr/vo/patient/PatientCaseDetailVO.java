/**
 *
 */
package com.naiterui.ehp.bs.emr.vo.patient;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.naiterui.ehp.bs.emr.vo.DiagnosisRecomVO;
import org.apache.commons.lang3.builder.ToStringBuilder;

import com.naiterui.ehp.bs.emr.vo.MCaseFileImgVO;
import com.naiterui.ehp.bs.emr.vo.amc.AmcResultVO;
import com.naiterui.ehp.bs.emr.vo.scale.PatientScaleVO;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @since 2.16
 */
@ApiModel(value = "PatientCaseDetailVO", description = "病例详情VO")
public class PatientCaseDetailVO {

    @ApiModelProperty(value = "医生ID")
    private Long doctorId;
    /**
     * 医生名：<code>doctorName</code>
     */
    @ApiModelProperty(value = "医生名")
    private String doctorName;

    @ApiModelProperty(value = "医生职称")
    private String title;

    /**
     * 医院名：<code>hosptital</code>
     */
    @ApiModelProperty(value = "医院名")
    private String hospitalName;

    /**
     * 科室：<code>department</code>
     */
    @ApiModelProperty(value = "科室名称")
    private String departmentName;

    @ApiModelProperty(value = "填写来源：1-医生邀请填写；2-自己添加; 3-医生推送;4-线上诊室病历;5-患者填写量表")
    private Integer source;

    @ApiModelProperty(value = "id")
    private String id;

    @ApiModelProperty(value = "对应医生病历ID")
    private String drRecordId;

    @ApiModelProperty(value = "家庭成员姓名")
    private String name;

    @ApiModelProperty(value = "家庭成员性别")
    private Integer gender;

    @ApiModelProperty(value = "家庭成员年龄")
    private String age;

    @ApiModelProperty(value = "和本人关系:0：父亲；1：母亲；2：兄弟姐妹；3：子女；4：丈夫；5：妻子；6：本人；7：其他家庭成员 ")
    private Integer member;

    @ApiModelProperty(value = "哺乳或怀孕状态:1-哺乳中；2-怀孕中；3-不知道；4-都不是")
    private Integer pregnancy;
    /**
     * <身高>
     */
    @ApiModelProperty(value = "身高")
    private Integer height;
    /**
     * <体重>
     */
    @ApiModelProperty(value = "体重")
    private Integer weight;
    /**
     * 病情描述
     */
    @ApiModelProperty(value = "病情描述")
    private String description;
    /**
     * amc诊断id
     */
    @ApiModelProperty(value = "amc诊断id")
    private String amcId;
    /**
     * amc诊断结果
     */
    @ApiModelProperty(value = "amc诊断结果")
    private AmcResultVO amcResult;
    /**
     * <过敏药物>
     */
    @ApiModelProperty(value = "药物过敏史")
    private MSelectOrOthersVO medicAllergys;
    /**
     * <过往病史>
     */
    @ApiModelProperty(value = "既往病史")
    private MSelectOrOthersVO pastDiseases;
    /**
     * <家族病史。数组size=0标识无家族病>
     */
    @ApiModelProperty(value = "家族病史")
    private List<MFamilyDiseaseVO> familyDiseases;
    /**
     * <遗传病>
     */
    @ApiModelProperty(value = "遗传病史")
    private MSelectOrOthersVO hereditaryDiseases;
    /**
     * <吸烟情况>
     */
    @ApiModelProperty(value = "吸烟情况")
    private MSmokeVO smoke;

    /**
     * <饮酒情况>
     */
    @ApiModelProperty(value = "饮酒情况")
    private MDrinkVO drink;

    @ApiModelProperty(value = "就诊时间")
    private Long vistingTime;

    @ApiModelProperty(value = "病例完成时间")
    private Long finishTime;

    /**
     * 医嘱图片列表：<code>adviceList</code>
     */
    @ApiModelProperty(value = "医嘱图片列表")
    private List<MCaseFileImgVO> adviceList = new ArrayList<>();
    /**
     * 处方单图片列表：<code>prescriptionList</code>
     */
    @ApiModelProperty(value = "处方单图片列表")
    private List<MCaseFileImgVO> prescriptionList = new ArrayList<>();
    /**
     * 检验单图片列表：<code>checkList</code>
     */
    @ApiModelProperty(value = "检验单图片列表")
    private List<MCaseFileImgVO> checkList = new ArrayList<>();

    @ApiModelProperty(value = "病例图片集合")
    private List<MCaseFileImgVO> imgList = new ArrayList<>();

    @ApiModelProperty(value = "医生推送患者病例信息、线上诊室病历（拼装成医生病历模板）")
    private DoctorMedicalRecordVO doctorMedicalRecord;

    @ApiModelProperty(value = "患者填写的金数据表单")
    private PatientScaleVO patientScale;

    @ApiModelProperty(value = "创建时间")
    private Date createAt;

    @ApiModelProperty(value = "诊断")
    private String diagnosis;

    @ApiModelProperty(value = "诊断")
    private List<DiagnosisRecomVO> diagnosisInfoList;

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

    public String getHospitalName() {
        return this.hospitalName;
    }

    public void setHospitalName(String hospitalName) {
        this.hospitalName = hospitalName;
    }

    public String getDepartmentName() {
        return this.departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public Integer getSource() {
        return this.source;
    }

    public void setSource(Integer source) {
        this.source = source;
    }

    public String getId() {
        return this.id;
    }

    public void setId(String id) {
        this.id = id;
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

    public String getAge() {
        return this.age;
    }

    public void setAge(String age) {
        this.age = age;
    }

    public Integer getMember() {
        return this.member;
    }

    public void setMember(Integer member) {
        this.member = member;
    }

    public Integer getPregnancy() {
        return this.pregnancy;
    }

    public void setPregnancy(Integer pregnancy) {
        this.pregnancy = pregnancy;
    }

    public Integer getHeight() {
        return this.height;
    }

    public void setHeight(Integer height) {
        this.height = height;
    }

    public Integer getWeight() {
        return this.weight;
    }

    public void setWeight(Integer weight) {
        this.weight = weight;
    }

    public String getDescription() {
        return this.description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getAmcId() {
        return this.amcId;
    }

    public void setAmcId(String amcId) {
        this.amcId = amcId;
    }

    public AmcResultVO getAmcResult() {
        return this.amcResult;
    }

    public void setAmcResult(AmcResultVO amcResult) {
        this.amcResult = amcResult;
    }

    public MSelectOrOthersVO getMedicAllergys() {
        return this.medicAllergys;
    }

    public void setMedicAllergys(MSelectOrOthersVO medicAllergys) {
        this.medicAllergys = medicAllergys;
    }

    public MSelectOrOthersVO getPastDiseases() {
        return this.pastDiseases;
    }

    public void setPastDiseases(MSelectOrOthersVO pastDiseases) {
        this.pastDiseases = pastDiseases;
    }

    public List<MFamilyDiseaseVO> getFamilyDiseases() {
        return this.familyDiseases;
    }

    public void setFamilyDiseases(List<MFamilyDiseaseVO> familyDiseases) {
        this.familyDiseases = familyDiseases;
    }

    public MSelectOrOthersVO getHereditaryDiseases() {
        return this.hereditaryDiseases;
    }

    public void setHereditaryDiseases(MSelectOrOthersVO hereditaryDiseases) {
        this.hereditaryDiseases = hereditaryDiseases;
    }

    public MSmokeVO getSmoke() {
        return this.smoke;
    }

    public void setSmoke(MSmokeVO smoke) {
        this.smoke = smoke;
    }

    public MDrinkVO getDrink() {
        return this.drink;
    }

    public void setDrink(MDrinkVO drink) {
        this.drink = drink;
    }

    public Long getVistingTime() {
        return this.vistingTime;
    }

    public void setVistingTime(Long vistingTime) {
        this.vistingTime = vistingTime;
    }

    public Long getFinishTime() {
        return this.finishTime;
    }

    public void setFinishTime(Long finishTime) {
        this.finishTime = finishTime;
    }

    public List<MCaseFileImgVO> getAdviceList() {
        return this.adviceList;
    }

    public void setAdviceList(List<MCaseFileImgVO> adviceList) {
        this.adviceList = adviceList;
    }

    public List<MCaseFileImgVO> getPrescriptionList() {
        return this.prescriptionList;
    }

    public void setPrescriptionList(List<MCaseFileImgVO> prescriptionList) {
        this.prescriptionList = prescriptionList;
    }

    public List<MCaseFileImgVO> getCheckList() {
        return this.checkList;
    }

    public void setCheckList(List<MCaseFileImgVO> checkList) {
        this.checkList = checkList;
    }

    public List<MCaseFileImgVO> getImgList() {
        return this.imgList;
    }

    public void setImgList(List<MCaseFileImgVO> imgList) {
        this.imgList = imgList;
    }

    public DoctorMedicalRecordVO getDoctorMedicalRecord() {
        return this.doctorMedicalRecord;
    }

    public void setDoctorMedicalRecord(DoctorMedicalRecordVO doctorMedicalRecord) {
        this.doctorMedicalRecord = doctorMedicalRecord;
    }

    public PatientScaleVO getPatientScale() {
        return this.patientScale;
    }

    public void setPatientScale(PatientScaleVO patientScale) {
        this.patientScale = patientScale;
    }

    public String getDrRecordId() {
        return drRecordId;
    }

    public void setDrRecordId(String drRecordId) {
        this.drRecordId = drRecordId;
    }

    public Date getCreateAt() {
        return createAt;
    }

    public void setCreateAt(Date createAt) {
        this.createAt = createAt;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
