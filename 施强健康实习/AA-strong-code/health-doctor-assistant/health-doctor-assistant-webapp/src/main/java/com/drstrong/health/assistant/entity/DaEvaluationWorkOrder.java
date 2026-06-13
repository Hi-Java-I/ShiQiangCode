package com.drstrong.health.assistant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 满意度评价 工单关联表
 * </p>
 *
 * @author 焦宇盛
 * @since 2023-11-07
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("da_evaluation_work_order")
@ApiModel(value = "DaEvaluationWorkOrder对象", description = "满意度评价 工单关联表")
public class DaEvaluationWorkOrder implements Serializable {

  private static final long serialVersionUID = 1L;

  @ApiModelProperty("主键")
  @TableId(value = "id", type = IdType.AUTO)
  private Long id;

  @ApiModelProperty("医生助手id")
  @TableField("uc_doctor_assistant_id")
  private Long ucDoctorAssistantId;

  @ApiModelProperty("医生助手姓名")
  @TableField("assistant_name")
  private String assistantName;

  @ApiModelProperty("患者用户中心id")
  @TableField("uc_patient_id")
  private Long ucPatientId;

  @ApiModelProperty("工单ID")
  @TableField("work_order_id")
  private Long workOrderId;

  @ApiModelProperty("满意度id")
  @TableField("evaluation_id")
  private Long evaluationId;

  @ApiModelProperty("创建时间")
  @TableField("created_at")
  private LocalDateTime createdAt;

  @ApiModelProperty("创建人")
  @TableField("created_by")
  private Long createdBy;

  @ApiModelProperty("修改时间")
  @TableField("changed_at")
  private LocalDateTime changedAt;

  @ApiModelProperty("修改人")
  @TableField("changed_by")
  private Long changedBy;

  @ApiModelProperty("是否删除 0：正常 1：删除")
  @TableField("del_flag")
  private Boolean delFlag;

  @ApiModelProperty("工单业务类型")
  @TableField("business_type")
  private Integer businessType;

  @ApiModelProperty("ERP ID")
  @TableField("erp_id")
  private String erpId;
}
