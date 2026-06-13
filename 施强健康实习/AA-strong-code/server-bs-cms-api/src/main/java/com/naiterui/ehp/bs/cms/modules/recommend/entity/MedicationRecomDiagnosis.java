package com.naiterui.ehp.bs.cms.modules.recommend.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.naiterui.ehp.bs.cms.common.entity.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("dr_medication_recom_diagnosis")
public class MedicationRecomDiagnosis extends BaseEntity {

    /**
     * 推荐ID
     */
    private Long recommendId;
    /**
     * 诊断ID
     */
    private Long diagnosisId;
    /**
     * 诊断名
     */
    private String name;
    /**
     * 诊断库类别 0:标准库, 1:自定义
     */
    private Integer type;

    /**
     * 处方类型 0：线上  1：线下
     */
    private Integer prescriptionType;

}
