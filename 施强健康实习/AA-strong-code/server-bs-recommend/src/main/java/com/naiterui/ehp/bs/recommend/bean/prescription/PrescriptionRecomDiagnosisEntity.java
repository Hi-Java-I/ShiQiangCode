package com.naiterui.ehp.bs.recommend.bean.prescription;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * 处方推荐诊断表
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("prescription_recom_diagnosis")
public class PrescriptionRecomDiagnosisEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    /**
     * 处方种类：1 西药处方 2 中药处方
     */
    private Integer recomType;

    /**
     * 互联网医院ID：0 桐庐与海南 1 海南 2桐庐
     */
    private Integer agencyId;
    /**
     * 处方推荐ID
     */
    private Long prescriptionRecomId;
    /**
     * 诊断ID
     */
    private Long diagnosisId;
    /**
     * 诊断名称
     */
    private String diagnosisName;

    private Date createdAt;

    private String createdBy;

    private Date changedAt;

    private String changedBy;

    private Integer version;

    private Integer invalid;

    @TableLogic
    private Integer deleteFlag;
}
