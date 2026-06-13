/**
 *
 */
package com.naiterui.ehp.bs.recommend.bean;

import javax.persistence.*;
import java.util.Date;

import static javax.persistence.GenerationType.IDENTITY;

/**
 * 推荐用药处方诊断记录
 * @author guoyongxiang
 * @since 2.9.0
 */
@Entity
@Table(name = "dr_medication_recom_diagnosis")
public class DrMedicationRecomDiagnosis {

    /** 主键 */
    private Long id;
    /** 推荐ID */
    private Long recommendId;
    /** 诊断ID */
    private Long diagnosisId;
    /** 诊断名 */
    private String name;
    /** 诊断类型 0默认历史数据(根据处方类型走)  1西医诊断  2中医诊断 */
    private Integer diagnosisType;
    /** 诊断库类别 0:标准库, 1:自定义 */
    private Integer type;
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

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    /** 处方类型 0：线上  1：线下 */
    private Integer prescriptionType;
    /**
     * 诊断备注
     */
    private String remark;

    public DrMedicationRecomDiagnosis() {
        super();
    }

    public DrMedicationRecomDiagnosis(Long recommendId, Long diagnosisId, Integer diagnosisType, String name, Integer type, String remark) {
        super();
        this.recommendId = recommendId;
        this.diagnosisId = diagnosisId;
        this.diagnosisType = diagnosisType;
        this.name = name;
        this.type = type;
        this.createdAt = new Date();
        this.createdBy = "recomSystem";
        this.changedAt = new Date();
        this.changedBy = "recomSystem";
        this.prescriptionType = 0;
        this.remark = remark == null ? "" : remark;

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

    @Column(name = "recommend_id")
    public Long getRecommendId() {
        return recommendId;
    }

    public void setRecommendId(Long recommendId) {
        this.recommendId = recommendId;
    }

    @Column(name = "diagnosis_id")
    public Long getDiagnosisId() {
        return diagnosisId;
    }

    public void setDiagnosisId(Long diagnosisId) {
        this.diagnosisId = diagnosisId;
    }

    @Column(name = "name")
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Column(name = "type")
    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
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

    @Column(name = "prescription_type", columnDefinition = "tinyint")
    public Integer getPrescriptionType() {
        return prescriptionType;
    }

    public void setPrescriptionType(Integer prescriptionType) {
        this.prescriptionType = prescriptionType;
    }

    @Column(name = "diagnosis_type", columnDefinition = "tinyint")
    public Integer getDiagnosisType() {
        return diagnosisType;
    }

    public void setDiagnosisType(Integer diagnosisType) {
        this.diagnosisType = diagnosisType;
    }
}
