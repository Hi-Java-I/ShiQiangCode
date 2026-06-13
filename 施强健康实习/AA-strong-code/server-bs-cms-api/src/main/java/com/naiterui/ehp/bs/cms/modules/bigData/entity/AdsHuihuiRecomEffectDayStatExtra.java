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
 * 推荐处方有效率统计表拓展表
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
public class AdsHuihuiRecomEffectDayStatExtra implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final int SHOW_SWITCH_OFF = 0;
    public static final int SHOW_SWITCH_ON = 1;
    public static final String DEFAULT_RATE = "0.00%";
    public static final BigDecimal DEFAULT_CUSTOM_RATE = new BigDecimal("0.00");

    @ApiModelProperty("主键id")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("推荐处方模板ID")
    private Long prescriptionRecomId;

    @ApiModelProperty("处方编号")
    private String prescriptionSn;

    @ApiModelProperty("医生端展示开关：0-关闭  1-打开")
    private Integer effectiveDoctorShowSwitch;

    @ApiModelProperty("处方业务类型 1:协定方 4:推荐处方")
    private Integer prescriptionBusinessType;

    @ApiModelProperty("有效率展示值的开关：0-展示系统有效率  1-展示自定义有效率")
    private Integer effectiveValueSwitch;

    @ApiModelProperty("自定义有效率")
    private BigDecimal customEfficiency;

    @ApiModelProperty("创建时间")
    private Date createdAt;

    @ApiModelProperty("更新时间")
    private Date changedAt;

}
