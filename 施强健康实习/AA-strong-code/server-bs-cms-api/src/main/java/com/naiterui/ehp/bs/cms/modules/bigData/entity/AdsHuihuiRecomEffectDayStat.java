package com.naiterui.ehp.bs.cms.modules.bigData.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * <p> 包含JPA相关注解的entity
 * 推荐处方有效率统计表
 * </p>
 *
 * @author xushaohua
 * @since 2023-09-14
 */
//@Data
//@AllArgsConstructor
//@NoArgsConstructor
//@TableName("ads_huihui_recom_effect_day_stat")
//@ApiModel(value = "AdsHuihuiRecomDiagEffectDayStat对象", description = "推荐处方有效率统计表")
//@Table(name = "ads_huihui_recom_effect_day_stat")
//@Entity

@Data
@Accessors(chain = true)
public class AdsHuihuiRecomEffectDayStat implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("主键id")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("推荐处方模板ID")
    private Long prescriptionRecomId;

    @ApiModelProperty("治愈处方数")
    // @TableField("cure_cnt")
    private Long cureCnt;

    @ApiModelProperty("有效加治愈处方数")
    // @TableField("effective_cnt")
    private Long effectiveCnt;

    @ApiModelProperty("判定无效处方数")
    // @TableField("invalid_cnt")
    private Long invalidCnt;

    @ApiModelProperty("处方判定数")
    // @TableField("judge_cnt")
    private Long judgeCnt;

    @ApiModelProperty("有效率")
    // @TableField("valid_rate")
    private BigDecimal validRate;

    @ApiModelProperty("治愈率")
    // @TableField("cure_rate")
    private BigDecimal cureRate;

    @ApiModelProperty("创建时间")
    // @TableField("created_at")
    private Date createdAt;

    @ApiModelProperty("更新时间")
    // @TableField("changed_at")
    private Date changedAt;

}
