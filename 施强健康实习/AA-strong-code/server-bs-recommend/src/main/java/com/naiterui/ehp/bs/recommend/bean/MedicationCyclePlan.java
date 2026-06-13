package com.naiterui.ehp.bs.recommend.bean;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;
import java.math.BigDecimal;

/**
 * 药品用药周期计划表实体类
 */
@Accessors(chain = true)
@Data
@TableName("medication_cycle_plan")
public class MedicationCyclePlan {

    public static final int ONLINE = 1;
    public static final int OFFLINE = 2;
    public static final int STATUS_EFFECTIVE = 1;
    public static final int STATUS_INVALID = 0;
    public static final int JOIN_GROUP_NONE = 0;
    public static final int JOIN_GROUP_IN = 1;
    public static final int JOIN_GROUP_OUT = 2;
    public static final int NEED_NEXT_DAY = 1;;

    /** 主键 ID */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /** 1-线上处方 2-线下处方 */
    private Integer prescriptionOnline;

    /** 药品SKU编码  若为协定方则是协定方的编码（不拆分中药） */
    private String skuCode;

    /** 药品 SKU ID */
    private Long skuId;

    /** 药品名 */
    private String skuName;

    /** 处方编号 */
    private String serialNumber;

    /**
     *  就诊人ID
     */
    private Long patientProfileId;


    /** 临观活动组 ID */
//    private Long observationGroupId;

    /** 患者用户中心 ID */
    private Long ucPatientId;

    /** 医生用户中心 ID */
    private Long ucDoctorId;

    /** 是否生效：0-未生效 1-生效（签收） */
    private Integer medicationCycleStatus;

    /** 是否入组药品：0-未判定 1-入组药品 2-非入组药品 */
//    private Integer joinGroupMedication;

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

    /** 药品周期是否生效：0-未生效  1-生效（购买或签收） */
    private Integer validCaseCycleStatus;

    /** 单药品配置用药天数 */
    private BigDecimal singleCycleDays;

    /** 药品数量 */
    private BigDecimal skuNum;

    /** 退款金额 */
    private BigDecimal returnPrice;

    /** 订单金额 */
    private BigDecimal payAmount;

    /** 退款比例 */
    private BigDecimal refundRate;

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

    /** 是否删除（0：未删除，1：删除） */
    @TableLogic
    private Boolean delFlag;
}