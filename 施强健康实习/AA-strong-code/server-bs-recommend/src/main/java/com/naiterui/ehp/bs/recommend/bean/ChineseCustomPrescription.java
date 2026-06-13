package com.naiterui.ehp.bs.recommend.bean;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import javax.persistence.*;
import java.util.Date;

import static javax.persistence.GenerationType.IDENTITY;

@Entity
@Table(name = "chinese_custom_prescription")
public class ChineseCustomPrescription {
    private Long id;
    private String name;
    private Long doctorId;
//    private Long ucDoctorId;
    private String diagnosis;
    private String diagnosisKeyword;
    private Long groupId;
    private String groupName;
    private Integer dosageType;
    private String medicineDetail;
    private String summation;
    private String usageDosage;
    private String advice;
    private Integer consultReminder;
    private String taboo;
    private Integer postsNum;
    private Long prescriptionAmount;
    private Date createdAt;
    private Date changedAt;
    private Integer version;
    private Integer invalid;
    private Integer frequency;
    private Long prescriptionId;

    @Id
    @GeneratedValue(strategy = IDENTITY)
    @Column(name = "id", unique = true, nullable = false)
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Basic
    @Column(name = "name", nullable = false, length = 200)
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Basic
    @Column(name = "doctor_id", nullable = false)
    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

//    @Basic
//    @Column(name = "uc_doctor_id", nullable = false)
//    public Long getUcDoctorId() {
//        return ucDoctorId;
//    }
//
//    public void setUcDoctorId(Long ucDoctorId) {
//        this.ucDoctorId = ucDoctorId;
//    }

    @Basic
    @Column(name = "diagnosis", nullable = false, length = 1000)
    public String getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis;
    }

    @Basic
    @Column(name = "diagnosis_keyword", nullable = false, length = 1000)
    public String getDiagnosisKeyword() {
        return diagnosisKeyword;
    }

    public void setDiagnosisKeyword(String diagnosisKeyword) {
        this.diagnosisKeyword = diagnosisKeyword;
    }

    @Basic
    @Column(name = "group_id", nullable = false)
    public Long getGroupId() {
        return groupId;
    }

    public void setGroupId(Long groupId) {
        this.groupId = groupId;
    }

    @Basic
    @Column(name = "group_name", nullable = false, length = 200)
    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    @Basic
    @Column(name = "dosage_type", nullable = false)
    public Integer getDosageType() {
        return dosageType;
    }

    public void setDosageType(Integer dosageType) {
        this.dosageType = dosageType;
    }

    @Basic
    @Column(name = "medicine_detail",columnDefinition = "text")
    public String getMedicineDetail() {
        return medicineDetail;
    }

    public void setMedicineDetail(String medicineDetail) {
        this.medicineDetail = medicineDetail;
    }

    @Basic
    @Column(name = "summation", nullable = false, length = 1000)
    public String getSummation() {
        return summation;
    }

    public void setSummation(String summation) {
        this.summation = summation;
    }

    @Basic
    @Column(name = "usage_dosage", nullable = false, length = 1000)
    public String getUsageDosage() {
        return usageDosage;
    }

    public void setUsageDosage(String usageDosage) {
        this.usageDosage = usageDosage;
    }

    @Basic
    @Column(name = "advice", nullable = false, length = 1000)
    public String getAdvice() {
        return advice;
    }

    public void setAdvice(String advice) {
        this.advice = advice;
    }

    @Basic
    @Column(name = "consult_reminder", nullable = false)
    public Integer getConsultReminder() {
        return consultReminder;
    }

    public void setConsultReminder(Integer consultReminder) {
        this.consultReminder = consultReminder;
    }

    @Basic
    @Column(name = "taboo", nullable = false, length = 1000)
    public String getTaboo() {
        return taboo;
    }

    public void setTaboo(String taboo) {
        this.taboo = taboo;
    }

    @Basic
    @Column(name = "posts_num", nullable = false)
    public Integer getPostsNum() {
        return postsNum;
    }

    public void setPostsNum(Integer postsNum) {
        this.postsNum = postsNum;
    }

    @Basic
    @Column(name = "prescription_amount", nullable = false)
    public Long getPrescriptionAmount() {
        return prescriptionAmount;
    }

    public void setPrescriptionAmount(Long prescriptionAmount) {
        this.prescriptionAmount = prescriptionAmount;
    }

    @Basic
    @Column(name = "created_at", nullable = false)
    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    @Basic
    @Column(name = "changed_at", nullable = false)
    public Date getChangedAt() {
        return changedAt;
    }

    public void setChangedAt(Date changedAt) {
        this.changedAt = changedAt;
    }

    @Basic
    @Version
    @Column(name = "version", nullable = false)
    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    @Basic
    @Column(name = "invalid", nullable = false)
    public Integer getInvalid() {
        return invalid;
    }

    public void setInvalid(Integer invalid) {
        this.invalid = invalid;
    }

    @Basic
    @Column(name = "frequency", nullable = false)
    public Integer getFrequency() {
        return frequency;
    }

    public void setFrequency(Integer frequency) {
        this.frequency = frequency;
    }

    @Basic
    @Column(name = "prescription_id", nullable = false)
    public Long getPrescriptionId() {
        return prescriptionId;
    }

    public void setPrescriptionId(Long prescriptionId) {
        this.prescriptionId = prescriptionId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        ChineseCustomPrescription that = (ChineseCustomPrescription) o;

        return new EqualsBuilder()
                .append(id, that.id)
                .append(name, that.name)
                .append(doctorId, that.doctorId)
                .append(diagnosis, that.diagnosis)
                .append(diagnosisKeyword, that.diagnosisKeyword)
                .append(groupId, that.groupId)
                .append(groupName, that.groupName)
                .append(dosageType, that.dosageType)
                .append(medicineDetail, that.medicineDetail)
                .append(summation, that.summation)
                .append(usageDosage, that.usageDosage)
                .append(advice, that.advice)
                .append(consultReminder, that.consultReminder)
                .append(taboo, that.taboo)
                .append(postsNum, that.postsNum)
                .append(prescriptionAmount, that.prescriptionAmount)
                .append(createdAt, that.createdAt)
                .append(changedAt, that.changedAt)
                .append(version, that.version)
                .append(invalid, that.invalid)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(id)
                .append(name)
                .append(doctorId)
                .append(diagnosis)
                .append(diagnosisKeyword)
                .append(groupId)
                .append(groupName)
                .append(dosageType)
                .append(medicineDetail)
                .append(summation)
                .append(usageDosage)
                .append(advice)
                .append(consultReminder)
                .append(taboo)
                .append(postsNum)
                .append(prescriptionAmount)
                .append(createdAt)
                .append(changedAt)
                .append(version)
                .append(invalid)
                .toHashCode();
    }
}
