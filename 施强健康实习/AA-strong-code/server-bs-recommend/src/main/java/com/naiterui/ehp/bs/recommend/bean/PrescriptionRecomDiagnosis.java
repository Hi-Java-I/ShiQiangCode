package com.naiterui.ehp.bs.recommend.bean;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * 处方推荐诊断表
 */
@Data
@Table(name = "prescription_recom_diagnosis")
@Entity
public class PrescriptionRecomDiagnosis implements Serializable {

    private static final long serialVersionUID = -2745734510090451781L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;
    /**
     * 处方种类：1 西药处方 2 中药处方
     */
    @Column(name = "recom_type")
    private Integer recomType;

    /**
     * 互联网医院ID：0 桐庐与海南 1 海南 2桐庐
     */
    @Column(name = "agency_id")
    private Integer agencyId;

    /**
     * 处方推荐ID
     */
    @Column(name = "prescription_recom_id")
    private Long prescriptionRecomId;
    /**
     * 诊断ID
     */
    @Column(name = "diagnosis_id")
    private Long diagnosisId;
    /**
     * 诊断名称
     */
    @Column(name = "diagnosis_name")
    private String diagnosisName;

    @Column(name = "created_at")
    private Date createdAt;

    @Column(name = "created_by")
    private String createdBy;

    @Column(name = "changed_at")
    private Date changedAt;

    @Column(name = "changed_by")
    private String changedBy;

    @Version
    private Integer version;

    @Column(name = "invalid")
    private Integer invalid;
}
