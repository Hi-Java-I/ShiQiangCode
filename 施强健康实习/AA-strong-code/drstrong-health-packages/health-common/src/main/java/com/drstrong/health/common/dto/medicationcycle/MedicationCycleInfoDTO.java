package com.drstrong.health.common.dto.medicationcycle;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 查询用药计划入参
 * @author wuheng
 */
@Data
public class MedicationCycleInfoDTO implements Serializable {
    private static final long serialVersionUID = 1176925472178600240L;


    /** 主键 ID */
    private Long id;

    /** 1-线上处方 2-线下处方 */
    private Integer prescriptionOnline;

    /** 药品 SKU 编码 */
    private String skuCode;

    /** 药品 SKU ID */
    private Long skuId;

    /** 药品名 */
    private String skuName;

    /** 处方编号 */
    private String serialNumber;

    /** 临观活动组 ID */
    private Long observationGroupId;

    /** 患者用户中心 ID */
    private Long ucPatientId;

    /** 医生用户中心 ID */
    private Long ucDoctorId;

    /** 是否生效：0-未生效 1-生效（签收） */
    private Integer medicationCycleStatus;

    /** 是否入组药品：0-未判定 1-入组药品 2-非入组药品 */
    private Integer joinGroupMedication;

    /** 用法用量（JSON 格式） */
    private String usageDosage;

    /** 签收时间 */
    private Date signingTime;

    /** 用药开始时间 */
    private Date medicationStartTime;

    /** 用药结束时间 */
    private Date medicationEndTime;

    /** 最终用药结束时间 */
    private Date finalMedicationEndDate;

    /** 用药天数 */
    private BigDecimal cycleDays;

    /** 售后用药天数 */
    private BigDecimal postsaleCycleDays;

    /** 售后单编号 */
    private String postsaleSn;

    /** 备注 */
    private String remark;

    /** 创建人 */
    private Long createdBy;

    /** 创建时间 */
    private Date createdAt;

    /** 修改人 */
    private Long changedBy;

    /** 修改时间 */
    private Date changedAt;


}
