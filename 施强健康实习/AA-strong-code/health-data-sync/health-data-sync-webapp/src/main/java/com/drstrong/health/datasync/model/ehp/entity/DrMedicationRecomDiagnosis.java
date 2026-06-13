package com.drstrong.health.datasync.model.ehp.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * @author huangpeng
 * @description DrMedicationRecomDiagnosis
 * @since 2024/6/12
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("dr_medication_recom_diagnosis")
public class DrMedicationRecomDiagnosis extends Model<DrMedicationRecomDiagnosis> {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long recommendId;

    private Long diagnosisId;

    private String name;

    private Integer type;

    private Integer diagnosisType;

    private Date createdAt;

    private String createdBy;

    private String changedBy;

    private Date changedAt;

    private Integer version;

    private Integer prescriptionType;

    private String remark;
}
