/**
 * 
 */
package com.naiterui.ehp.bs.recommend.bean;

import javax.persistence.*;
import java.util.Date;

import static javax.persistence.GenerationType.IDENTITY;

/**
 * 中医常用处方诊断表
 */
@Entity
@Table(name = "chinese_custom_prescription_diagnosis")
public class ChineseCustomPrescriptionDiagnosis {

    /** 主键 */
    private Long id;
    /** 常用处方ID */
    private Long prescriptionId;
    /** 诊断ID */
    private Long diagnosisId;
    /** 诊断名 */
    private String diagnosisName;
    /** 创建时间 */
    private Date createdAt;
    /** 创建人 */
    private String createdBy;
    /** 修改时间 */
    private Date changedAt;
    /** 修改时间 */
    private String changedBy;
    /** 乐观锁 */
    private Integer version;
    private Integer invalid;

    public ChineseCustomPrescriptionDiagnosis() {
        super();
    }

    public ChineseCustomPrescriptionDiagnosis(Long prescriptionId, Long diagnosisId, String diagnosisName, Integer invalid) {
        super();
        this.prescriptionId = prescriptionId;
        this.diagnosisId = diagnosisId;
        this.diagnosisName = diagnosisName;
        this.createdAt = new Date();
        this.createdBy = "system";
        this.changedAt = new Date();
        this.changedBy = "system";
        this.invalid = invalid;
    }

    @Id
    @Column(name = "id", unique = true, nullable = false)
    @GeneratedValue(strategy = IDENTITY)
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Column(name = "prescription_id")
    public Long getPrescriptionId() {
        return prescriptionId;
    }

    public void setPrescriptionId(Long prescriptionId) {
        this.prescriptionId = prescriptionId;
    }

    @Column(name = "diagnosis_id")
    public Long getDiagnosisId() {
        return diagnosisId;
    }

    public void setDiagnosisId(Long diagnosisId) {
        this.diagnosisId = diagnosisId;
    }

    @Column(name = "diagnosis_name")
    public String getDiagnosisName() {
        return diagnosisName;
    }

    public void setDiagnosisName(String diagnosisName) {
        this.diagnosisName = diagnosisName;
    }

    @Column(name = "created_at")
    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    @Column(name = "created_by")
    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    @Column(name = "changed_at")
    public Date getChangedAt() {
        return changedAt;
    }

    public void setChangedAt(Date changedAt) {
        this.changedAt = changedAt;
    }

    @Column(name = "changed_by")
    public String getChangedBy() {
        return changedBy;
    }

    public void setChangedBy(String changedBy) {
        this.changedBy = changedBy;
    }

    @Version
    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    @Column(name = "invalid")
    public Integer getInvalid() {
        return invalid;
    }

    public void setInvalid(Integer invalid) {
        this.invalid = invalid;
    }
}
