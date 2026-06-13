package com.naiterui.ehp.bs.recommend.bean;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 医患有效病例记录表
 */
@Accessors(chain = true)
@Data
@TableName("doctor_patient_valid_case_record")
public class DoctorPatientValidCaseRecord {

    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty("主键ID")
    private Long id;

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("医生UCID")
    private Long ucDoctorId;

    @ApiModelProperty("患者ID")
    private Long ucPatientId;

    @ApiModelProperty("患者入组表ID")
    private String projectPatientIds;

    @ApiModelProperty("项目ID")
    private Long projectId;

    @ApiModelProperty("临观活动组表ID  activityProjectOrgGroupId")
    private Long activityGroupId;

    @ApiModelProperty("入组组名")
    private String  activityGroupName;

    @ApiModelProperty("关联用药周期IDs")
    private String medicationCycleIds;

    @ApiModelProperty("连续开药药品周期数")
    private BigDecimal continuousMedicationCycle;

    @ApiModelProperty("判定边界周期数")
    private BigDecimal boundaryCycle;

    @ApiModelProperty("有效病例有效用药时间范围 默认21天")
    private BigDecimal validCaseBeforeDays;

    @ApiModelProperty("判定时间")
    private Date determinationTime;

    @ApiModelProperty("判定状态：是否有效（0-无效，1-有效）")
    private Integer validFlag;

    @ApiModelProperty("备注")
    private String remarks;

    @ApiModelProperty("创建人")
    private Long createdBy;

    @ApiModelProperty("创建时间")
    private Date createdAt;

    @ApiModelProperty("修改人")
    private Long changedBy;

    @ApiModelProperty("修改时间")
    private Date changedAt;

    @ApiModelProperty("是否删除（0：未删除，1：删除）")
    @TableLogic
    private Boolean delFlag;
}