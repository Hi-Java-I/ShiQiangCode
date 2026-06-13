package com.naiterui.ehp.bs.emr.entity.mongo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.emr.vo.DiagnosisRecomVO;
import com.naiterui.ehp.bs.emr.vo.healtharchives.OnlineCaseDetailVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.mongodb.core.mapping.Document;

import java.io.Serializable;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * 病历记录
 *
 * @author lichaopi
 * @since 1.0.0
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@SuppressWarnings({ "unused", "WeakerAccess" })
@Document(collection = "medical_record")
public class MedicalRecord extends BaseMedicalRecord implements Serializable {

    @Deprecated
    public static final int CASETYPE_OLDRECORD = 0;
    @Deprecated
    public static final int CASETYPE_OLDCASE = 1;
    public static final int CASETYPE_RECOM = 2;
    public static final int CASETYPE_PATIENTRECORD = 3;
    public static final int CASETYPE_DOCTORRECORD = 4;
    @Deprecated
    public static final int CASETYPE_OLDDESREOCRD = 5;
    @Deprecated
    public static final int CASETYPE_OLDDESRECOM = 6;
    public static final int CASETYPE_DOCTORRECORD_RECOM = 7;
    public static final int CASETYPE_CONSULT = 8;
    public static final int CASETYPE_PATIENT_SCALE = 9;
    // 0:原诊疗记录,1:患者原病例,2:系统处方,3:患者发送病例,4:医生填写病历,5:带基本病情诊疗记录,6:带基本病情系统处方,7:医生带处方病历，8:线上诊室病历 9:患者填写量表
    /**
     * 病历失效状态 正常 0
     */
    public static final int INVALID_STATUS_NORMAL = 0;
    /**
     * 病历失效状态 失效 1
     */
    public static final int INVALID_STATUS_INVALID = 1;
    /**
     * 暂存
     */
    public static final int TEMPORARY_YES = 1;
    /**
     * 非暂存
     */
    public static final int TEMPORARY_NO = 2;
    /**
     * 已发送
     */
    public static final boolean SEND_YES = true;
    /**
     * 病历删除状态：1：已删除
     */
    public static final int AVAILABLE_YES = 1;
    /**
     * 病历删除状态：0：未删除
     */
    public static final int AVAILABLE_NO = 0;
    private static final long serialVersionUID = 5576719509864042122L;

    /**
     * 医生id
     */
    private Long doctorId;
    /**
     * 医生姓名
     */
    private String doctorName;
    /**
     * 医生职称
     */
    private String title;
    /**
     * 科室
     */
    private String department;
    /**
     * 医院名称
     */
    private String hospitalName;

    /**
     * 医院id
     */
    private Integer hospitalId;

    /**
     * 科室id
     */
    private Integer departmentId;
    /**
     * 患者id
     */
    private Long patientId;

    /**
     * 就诊人id
     */
    private Long patientProfileId = 0L;

    /**
     * 患者姓名
     */
    private String name;
    /**
     * 0女1男2未知
     */
    private Integer gender;
    /**
     * 年龄
     */
    private Integer age;
    /**
     * 年龄单位:岁，个月，周
     */
    private String ageUnit;
    /**
     * 0:原诊疗记录,1:患者原病例,2:系统处方,3:患者发送病例,4:病历填写病历,5:带基本病情诊疗记录,6:带基本病情系统处方,7:带处方病历,8:线上诊室病历,9:患者填写量表
     */
    private Integer caseType;
    /**
     * 0：父亲；1：母亲；2：兄弟姐妹；3：子女；4：丈夫；5：妻子；6：本人；7：其他家庭成员
     */
    private Integer relation;

    /**
     * 同步数据标识
     */
    private Integer signs;
    /**
     * 暂存标识
     */
    private Integer temporary;
    /**
     * 发送标识：true已发送
     */
    private Boolean send;

    /**
     * 删除标识：1：删除：0或为空未删除
     */
    private Integer available;
    /**
     * 医生填写病历
     */
    private MedicalRecordDoctor recordDoctor;
    /**
     * 患者发送病历
     */
    private MedicalRecordFromPatient recordPatient;
    /**
     * 系统处方
     */
    private MedicalRecordRecom recordRecom;
    /**
     * 线上诊室病历
     */
    private MedicalRecordConsultRoom recordConsult;

    /**
     * 患者填写量表
     */
    private MedicalRecordScale recordScale;

    /**
     * 是否中医病历（1是 0否）
     */
    private Integer chineseMedicine;

    /**
     * 患者用户中心ID
     */
    private Long ucPatientId;

    /**
     * 医生用户中心ID
     */
    private Long ucDoctorId;


    /**
     * 数据迁移标志
     */
    private Integer dataFlag;

    /**
     * 互联网医院id：1海南，2桐庐
     */
    private Integer agencyId;

    /**
     * 患者自己删除线上病历标志：1表示已删除，null和0表示未删除，目前只有null的情况
     */
    private Integer patientDelete;

    public Integer getAgencyId() {
        return agencyId;
    }

    public void setAgencyId(Integer agencyId) {
        this.agencyId = agencyId;
    }

    public Integer getPatientDelete() {
        return patientDelete;
    }

    public void setPatientDelete(Integer patientDelete) {
        this.patientDelete = patientDelete;
    }

    /**
     * 诊断列表
     */
    private List<DiagnosisRecomVO> diagnosisInfoList;

    /**
     * 诊断名称
     */
    private String diagnosisNames;

    /**
     * 处方主诉
     */
    private String mainComplaint;

    /**
     * 处方Id
     */
    private Long prescriptionId;

    /**
     * 处方笺编号
     */
    private String prescriptionNumber;

    /**
     * 处方笺名称
     */
    private String prescriptionName;

    /**
     * 联合处方父编号
     */
    private String unionPreParentSn;

    /**
     * 0:联合处方 1:协定方 2:常用方 3:健康辅助方(暂不使用) 4:推荐处方
     */
    private Integer instanceBusinessType;

    /**
     * 处方实例数量
     */
    private Integer instanceNum;

    /**
     * 处方药品
     */
    private String prescriptionDrug;

    /**
     * 诊断 id
     */
    private Long sessionId;

    /**
     * 处方实例备注
     */
    private String remark;

    /**
     * 服用禁忌
     */
    private String taboo;

    /**
     * 医嘱
     */
    private String advice;

    @ApiModelProperty(value = "西药药品列表")
    private List<WesternMedicine> westernMedicineList;

    @ApiModelProperty(value = "中药处方信息")
    private ChineseMedicine chineseMedicineInfo;

    @ApiModelProperty(value = "协定方信息")
    private List<ChineseMedicine> protocolPrescriptionInfos;

    @ApiModelProperty(value = "处方子实例信息")
    private List<ChildPrescriptionInstanceInfo> prescriptionInstanceInfos;

    @Data
    @lombok.Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WesternMedicine{

        @ApiModelProperty(value = "药品 skuId")
        private Long skuId;

        @ApiModelProperty(value = "药品 sku 编码")
        private String skuNumber;

        @ApiModelProperty(value = "药品名称")
        private String medicationName;

        @ApiModelProperty(value = "数量")
        private Integer quantity;

        @ApiModelProperty(value = "价格")
        private Integer price;

        @ApiModelProperty(value = "用法用量")
        private String usages;

        @ApiModelProperty(value = "用药周期")
        private String dosageCycle;

        @ApiModelProperty(value = "用药周期单位")
        private String dosageCycleUnit;

        @ApiModelProperty(value = "备注")
        private String bakup;
    }


    @Data
    @lombok.Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ChineseMedicine {

        @ApiModelProperty(value = "处方名称")
        private String prescriptionName;

        @ApiModelProperty(value = "处方编码")
        private String prescriptionSn;

        @ApiModelProperty(value = "协定方实例ID")
        private Long recommendId;

        @ApiModelProperty(value = "协定方实例编号")
        private String serialNumber;

        @ApiModelProperty(value = "1 颗粒剂量  2 饮片剂量")
        private String dosageType;

        @ApiModelProperty(value = "药材信息")
        private  List<OnlineCaseDetailVO.ChineseMedicineDetail>  medicineDetail;

        @ApiModelProperty(value = "帖数")
        private Integer postsNum;

        @ApiModelProperty(value = "用法用量,字符拼接")
        private String usageDosage;

        @ApiModelProperty(value = "用法用量")
        private Usage usage;

        @ApiModelProperty(value = "服用禁忌")
        private String taboo;

        @ApiModelProperty(value = "医嘱")
        private String advice;

        @ApiModelProperty(value = "药房备注")
        private String pharmacyRemark;

        @ApiModelProperty(value = "小计")
        private Summation summation;


        @Data
        @lombok.Builder
        @NoArgsConstructor
        @AllArgsConstructor
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class Usage{
            @ApiModelProperty(value = "用药方式：内服 外敷")
            private String mode;
            @ApiModelProperty(value = "贴数")
            private Integer postsNum;
            @ApiModelProperty(value = "服用方式")
            private String takeMode;
            @ApiModelProperty(value = "服用时间")
            private String takeTime;
            @ApiModelProperty(value = "用药周期")
            private Double cycle;
            @ApiModelProperty(value = "用药周期单位")
            private String cycleUnit;
        }
    }



    @Data
    @ApiModel(value = "小计")
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Summation implements Serializable {
        @ApiModelProperty(value = "药品数量")
        private Integer num;
        @ApiModelProperty(value = "药品克数")
        private String grams;
        @ApiModelProperty(value = "药品价格")
        private String prices;
    }


    @Data
    @lombok.Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ApiModel(value = "中药药材详情")
    public static class ChineseMedicineDetail{
        @ApiModelProperty(value = "药品ID")
        private Long skuId;
        @ApiModelProperty(value = "药品编码")
        private String number;
        @ApiModelProperty(value = "编码")
        private String code;
        @ApiModelProperty(value = "药材名称")
        private String name;
        @ApiModelProperty(value = "当量")
        private String coefficient;
        @ApiModelProperty(value = "克数")
        private String gram;
        @ApiModelProperty(value = "饮片剂量克数")
        private String decoctionGram;
        @ApiModelProperty(value = "价格")
        private String price;
        @ApiModelProperty(value = "每克价格")
        private String gramPrice;
    }


    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @lombok.Builder
    public static class ChildPrescriptionInstanceInfo {

        @ApiModelProperty(value = "处方实例ID")
        private Long recommendId;

        @ApiModelProperty(value = "编码")
        private String serialNumber;

        @ApiModelProperty(value = "处方类型(1西药 2中药 3健康辅助方)")
        private Integer recomType;

        @ApiModelProperty(value = "来源类型:1协定方")
        private Integer sourceType;

    }

    public Integer getDataFlag() {
        return dataFlag;
    }

    public void setDataFlag(Integer dataFlag) {
        this.dataFlag = dataFlag;
    }

    public static final Integer CHINESE_MEDICINE = 1;

    public MedicalRecord() {

    }

    private MedicalRecord(Builder builder) {
        this.setId(builder.id);
        this.setDoctorId(builder.doctorId);
        this.setDoctorName(builder.doctorName);
        this.setTitle(builder.title);
        this.setDepartment(builder.department);
        this.setHospitalName(builder.hospitalName);
        this.setPatientId(builder.patientId);
        this.setName(builder.name);
        this.setGender(builder.gender);
        this.setAge(builder.age);
        this.setAgeUnit(builder.ageUnit);
        this.setCaseType(builder.caseType);
        this.setRelation(builder.relation);
        this.setCreateAt(builder.createAt);
        this.setCreateBy(builder.createBy);
        this.setHospitalId(builder.hospitalId);
        this.setDepartmentId(builder.departmentId);
        this.setSigns(builder.signs);
        this.setTemporary(builder.temporary);
        this.setSend(builder.send);
        this.setRecordDoctor(builder.recordDoctor);
        this.setRecordPatient(builder.recordPatient);
        this.setRecordRecom(builder.recordRecom);
        this.setRecordConsult(builder.recordConsult);
        this.setInvalid(builder.invalid);
        this.setInvalidTime(builder.invalidTime);
        this.setRecordScale(builder.recordScale);
        this.setChangeAt(builder.changedAt);
        this.setChangeBy(builder.changedBy);
        this.setUcPatientId(builder.ucPatientId);
        this.setUcDoctorId(builder.ucDoctorId);
    }

    public static Builder newBuilder() {
        return new Builder();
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

    public String getTitle() {
        return this.title;
    }

    public void setTitle(String title) {
        this.title = title;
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

    public Integer getHospitalId() {
        return this.hospitalId;
    }

    public void setHospitalId(Integer hospitalId) {
        this.hospitalId = hospitalId;
    }

    public Integer getDepartmentId() {
        return this.departmentId;
    }

    public void setDepartmentId(Integer departmentId) {
        this.departmentId = departmentId;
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

    public Integer getSigns() {
        return this.signs;
    }

    public void setSigns(Integer signs) {
        this.signs = signs;
    }

    public Integer getTemporary() {
        return this.temporary;
    }

    public void setTemporary(Integer temporary) {
        this.temporary = temporary;
    }

    public Boolean getSend() {
        return this.send;
    }

    public void setSend(Boolean send) {
        this.send = send;
    }

    public Integer getAvailable() {
        return this.available;
    }

    public void setAvailable(Integer available) {
        this.available = available;
    }

    public MedicalRecordDoctor getRecordDoctor() {
        return this.recordDoctor;
    }

    public void setRecordDoctor(MedicalRecordDoctor recordDoctor) {
        this.recordDoctor = recordDoctor;
    }

    public MedicalRecordFromPatient getRecordPatient() {
        return this.recordPatient;
    }

    public void setRecordPatient(MedicalRecordFromPatient recordPatient) {
        this.recordPatient = recordPatient;
    }

    public MedicalRecordRecom getRecordRecom() {
        return this.recordRecom;
    }

    public void setRecordRecom(MedicalRecordRecom recordRecom) {
        this.recordRecom = recordRecom;
    }

    public MedicalRecordConsultRoom getRecordConsult() {
        return this.recordConsult;
    }

    public void setRecordConsult(MedicalRecordConsultRoom recordConsult) {
        this.recordConsult = recordConsult;
    }

    public MedicalRecordScale getRecordScale() {
        return this.recordScale;
    }

    public void setRecordScale(MedicalRecordScale recordScale) {
        this.recordScale = recordScale;
    }

    public Integer getChineseMedicine() {
        return chineseMedicine;
    }

    public void setChineseMedicine(Integer chineseMedicine) {
        this.chineseMedicine = chineseMedicine;
    }

    public Long getUcPatientId() {
        return ucPatientId;
    }

    public void setUcPatientId(Long ucPatientId) {
        this.ucPatientId = ucPatientId;
    }

    public Long getUcDoctorId() {
        return ucDoctorId;
    }

    public void setUcDoctorId(Long ucDoctorId) {
        this.ucDoctorId = ucDoctorId;
    }

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }

    @SuppressWarnings("unused")
    public enum ERelation {
        /**
         * 父亲 0
         */
        RELATION_FATHER(0, "父亲"),
        /**
         * 母亲 1
         */
        RELATION_MOTHER(1, "母亲"),
        /**
         * 兄弟姐妹 2
         */
        RELATION_BS(2, "兄弟姐妹"),
        /**
         * 子女 3
         */
        RELATION_SON(3, "子女"),
        /**
         * 丈夫 4
         */
        RELATION_HANS(4, "丈夫"),
        /**
         * 妻子 5
         */
        RELATION_WIFE(5, "妻子"),
        /**
         * 本人 6
         */
        RELATION_ONESELF(6, "本人"),
        /**
         * 其他家庭成员
         */
        RELATION_OTHER(7, "其他家庭成员");
        private Integer value;
        private String name;

        ERelation(Integer value, String name) {
            this.value = value;
            this.name = name;
        }

        public static ERelation val(Integer val) {
            if (val == null) {
                return null;
            }
            // values()方法返回enum实例的数组
            return Arrays.stream(values()).filter(s -> val.intValue() == s.getValue().intValue()).findFirst().orElse(null);
        }

        public Integer getValue() {
            return this.value;
        }

        public void setValue(Integer value) {
            this.value = value;
        }

        public String getName() {
            return this.name;
        }

        public void setName(String name) {
            this.name = name;
        }

    }

    public enum AgeUnitEunm {
        /**
         * 周
         */
        WEEK("周"),
        /**
         * 个月
         */
        MONTH("个月"),
        /**
         * 岁
         */
        YEAR("岁");
        private String unit;

        AgeUnitEunm(String unit) {
            this.unit = unit;
        }

        public static AgeUnitEunm val(String unit) {
            if (StringUtils.isEmpty(unit)) {
                return null;
            }
            // values()方法返回enum实例的数组
            return Arrays.stream(values()).filter(s -> unit.equals(s.getUnit())).findFirst().orElse(null);
        }

        public String getUnit() {
            return this.unit;
        }
    }

    public enum GenderEnum {

        /**
         * 女
         */
        GENDER_FEMALE(0, "女"),
        /**
         * 男
         */
        GENDER_MALE(1, "男"),
        /**
         * 未知
         */
        GENDER_UNKNOWN(2, "未知");

        private Integer id;
        private String name;

        GenderEnum(Integer id, String name) {
            this.id = id;
            this.name = name;
        }

        public static GenderEnum val(Integer gender) {
            // values()方法返回enum实例的数组
            return Arrays.stream(values()).filter(s -> gender.intValue() == s.getId().intValue()).findFirst().orElse(null);
        }

        public Integer getId() {
            return this.id;
        }

        public String getName() {
            return this.name;
        }
    }

    public static final class Builder {
        private String id;
        private Long doctorId;
        private String doctorName;
        private String title;
        private String department;
        private String hospitalName;
        private Long patientId;
        private String name;
        private Integer gender;
        private Integer age;
        private String ageUnit;
        private Integer caseType;
        private Integer relation;
        private Date createAt;
        private String createBy;
        private Date changedAt;
        private String changedBy;
        private Integer hospitalId;
        private Integer departmentId;
        private Integer signs;
        private Integer temporary;
        private Boolean send;
        private MedicalRecordDoctor recordDoctor;
        private MedicalRecordFromPatient recordPatient;
        private MedicalRecordRecom recordRecom;
        private MedicalRecordConsultRoom recordConsult;
        private MedicalRecordScale recordScale;
        private Integer invalid;
        private Date invalidTime;
        private Integer chineseMedicine;
        private Long ucPatientId;
        private Long ucDoctorId;

        private Builder() {
        }

        public Builder id(String id) {
            this.id = id;
            return this;
        }

        public Builder doctorId(Long doctorId) {
            this.doctorId = doctorId;
            return this;
        }

        public Builder doctorName(String doctorName) {
            this.doctorName = doctorName;
            return this;
        }

        public Builder title(String title) {
            this.title = title;
            return this;
        }

        public Builder department(String department) {
            this.department = department;
            return this;
        }

        public Builder hospitalName(String hospitalName) {
            this.hospitalName = hospitalName;
            return this;
        }

        public Builder recordScale(MedicalRecordScale recordScale) {
            this.recordScale = recordScale;
            return this;
        }

        public Builder patientId(Long patientId) {
            this.patientId = patientId;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder gender(Integer gender) {
            this.gender = gender;
            return this;
        }

        public Builder age(Integer age) {
            this.age = age;
            return this;
        }

        public Builder ageUnit(String ageUnit) {
            this.ageUnit = ageUnit;
            return this;
        }

        public Builder caseType(Integer caseType) {
            this.caseType = caseType;
            return this;
        }

        public Builder relation(Integer relation) {
            this.relation = relation;
            return this;
        }

        public Builder createAt(Date createAt) {
            this.createAt = createAt;
            return this;
        }

        public Builder createBy(String createBy) {
            this.createBy = createBy;
            return this;
        }

        public Builder changedAt(Date changedAt) {
            this.changedAt = changedAt;
            return this;
        }

        public Builder changedBy(String changedBy) {
            this.changedBy = changedBy;
            return this;
        }

        public Builder hospitalId(Integer hospitalId) {
            this.hospitalId = hospitalId;
            return this;
        }

        public Builder departmentId(Integer departmentId) {
            this.departmentId = departmentId;
            return this;
        }

        public Builder signs(Integer signs) {
            this.signs = signs;
            return this;
        }

        public Builder temporary(Integer temporary) {
            this.temporary = temporary;
            return this;
        }

        public Builder send(Boolean send) {
            this.send = send;
            return this;
        }

        public Builder recordDoctor(MedicalRecordDoctor recordDoctor) {
            this.recordDoctor = recordDoctor;
            return this;
        }

        public Builder recordPatient(MedicalRecordFromPatient recordPatient) {
            this.recordPatient = recordPatient;
            return this;
        }

        public Builder recordRecom(MedicalRecordRecom recordRecom) {
            this.recordRecom = recordRecom;
            return this;
        }

        public Builder recordConsult(MedicalRecordConsultRoom recordConsult) {
            this.recordConsult = recordConsult;
            return this;
        }

        public Builder invalid(Integer invalid) {
            this.invalid = invalid;
            return this;
        }

        public Builder invalidTime(Date invalidTime) {
            this.invalidTime = invalidTime;
            return this;
        }

        public Builder chineseMedicine(Integer chineseMedicine) {
            this.chineseMedicine = chineseMedicine;
            return this;
        }

        public Builder ucPatientId(Long ucPatientId){
            this.ucPatientId = ucPatientId;
            return this;
        }

        public Builder ucDoctorId(Long ucDoctorId){
            this.ucDoctorId = ucDoctorId;
            return this;
        }

        public MedicalRecord build() {
            return new MedicalRecord(this);
        }
    }
}
