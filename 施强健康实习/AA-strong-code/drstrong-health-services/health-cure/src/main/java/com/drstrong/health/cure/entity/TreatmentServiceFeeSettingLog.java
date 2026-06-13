package com.drstrong.health.cure.entity;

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
 * <p>诊疗服务费设置记录表</p>
 *
 * @author 焦宇盛
 * @since 2023-12-20
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("treatment_service_fee_setting_log")
@ApiModel(value = "TreatmentServiceFeeSettingLog对象", description = "诊疗服务费设置记录表")
public class TreatmentServiceFeeSettingLog implements Serializable {

  private static final long serialVersionUID = 1L;

  public static final Integer FEE_TYPE_CONSULT = 1;

  public static final Integer FEE_TYPE_TREATMENT = 2;

  @ApiModelProperty("主键id")
  @TableId(value = "id", type = IdType.AUTO)
  private Long id;

  @ApiModelProperty("设置值")
  @TableField("setting_value")
  private Long settingValue;

  @ApiModelProperty("(价格) (分)")
  private Long payAmount;

  @ApiModelProperty("医生用户中心ID")
  @TableField("uc_doctor_id")
  private Long ucDoctorId;

  @ApiModelProperty("患者用户中心ID")
  @TableField("uc_patient_id")
  private Long ucPatientId;

  @ApiModelProperty("问诊id")
  @TableField("consult_id")
  private Long consultId;

  @ApiModelProperty("处方id")
  @TableField("recommend_id")
  private Long recommendId;

  @ApiModelProperty("方笺流水编号 V2.5.0")
  @TableField("recommend_sn")
  private String recommendSn;

  @TableField("parent_sn")
  private String parentSn;

  @TableField("fee_type")
  private Integer feeType;

  @ApiModelProperty("处方业务类型，1：西医处方 2：中医处方 3：健康辅助方")
  @TableField("recom_type")
  private Integer recomType;

  @ApiModelProperty("sku编码")
  @TableField("sku_code")
  private String skuCode;

  @ApiModelProperty("sku_id")
  @TableField("sku_id")
  private Long skuId;

  @ApiModelProperty("备注")
  @TableField("remark")
  private String remark;

  @ApiModelProperty("创建人")
  @TableField("created_by")
  private Long createdBy;

  @ApiModelProperty("创建时间")
  @TableField("created_at")
  private LocalDateTime createdAt;

  @ApiModelProperty("修改时间")
  @TableField("changed_at")
  private LocalDateTime changedAt;

  @ApiModelProperty("修改人")
  @TableField("changed_by")
  private Long changedBy;

  @ApiModelProperty("是否删除：0：正常 1：删除")
  @TableField("del_flag")
  private Boolean delFlag;

  @ApiModelProperty("乐观锁")
  @TableField("version")
  private Integer version;
}