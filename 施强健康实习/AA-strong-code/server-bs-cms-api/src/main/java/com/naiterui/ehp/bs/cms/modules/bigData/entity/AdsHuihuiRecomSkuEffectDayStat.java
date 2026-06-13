package com.naiterui.ehp.bs.cms.modules.bigData.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p> 包含JPA相关注解的entity
 * 药品有效率统计表
 * </p>
 *
 * @author 焦宇盛
 * @since 2023-09-09
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("ads_huihui_recom_sku_effect_day_stat")
@ApiModel(value = "AdsHuihuiRecomSkuEffectDayStat对象", description = "药品有效率统计表")
@Table( name = "ads_huihui_recom_sku_effect_day_stat")
@Entity
public class AdsHuihuiRecomSkuEffectDayStat implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("主键id")
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "id", nullable = false)
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("药品编号")
    @TableField("sku_code")
    private String skuCode;

    @ApiModelProperty("药品名称")
    @TableField("sku_name")
    private String skuName;

    @ApiModelProperty("诊断id")
    @TableField("diagnosis_id")
    private Long diagnosisId;

    @ApiModelProperty("诊断名称")
    @TableField("diagnosis_name")
    private String diagnosisName;

    @ApiModelProperty("治愈处方数")
    @TableField("cure_cnt")
    private Long cureCnt;

    @ApiModelProperty("有效加治愈处方数")
    @TableField("effective_cnt")
    private Long effectiveCnt;

    @ApiModelProperty("判定无效处方数")
    @TableField("invalid_cnt")
    private Long invalidCnt;

    @ApiModelProperty("处方判定数")
    @TableField("judge_cnt")
    private Long judgeCnt;

    @ApiModelProperty("有效率")
    @TableField("valid_rate")
    private BigDecimal validRate;

    @ApiModelProperty("治愈率")
    @TableField("cure_rate")
    private BigDecimal cureRate;

    @ApiModelProperty("创建时间")
    @TableField("created_at")
    private LocalDateTime createdAt;

    @ApiModelProperty("更新时间")
    @TableField("changed_at")
    private LocalDateTime changedAt;


}
