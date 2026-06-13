package com.drstrong.health.order.model.old;

import lombok.Data;

import java.util.Date;

/**
 * @ClassName MedicationRecomDiagnosis
 * @Description
 * @Author xuchenkang
 * @Date 2025/3/12 13:35
 */
@Data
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

    /** 处方类型 0：线上  1：线下 */
    private Integer prescriptionType;
    /**
     * 诊断备注
     */
    private String remark;
}
