package com.naiterui.ehp.bs.recommend.vo;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * @Auther: xck
 * @Date: 2025/03/15
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel(value = "MedicationRecomDrugCycleVO", description = "用药周期等信息")
@Data
public class MedicationRecomDrugCycleVO {

    @ApiModelProperty(value = "处方id")
    private Long id;

    @ApiModelProperty(value = "处方编号 ")
    private String serialNumber;

    @ApiModelProperty(value = "用药周期值")
    private Double drugCycleResult;

    @ApiModelProperty(value = "用药周期值")
    private Integer recomType;

    @ApiModelProperty(value = "用药周期值")
    private String usageDosage;

    @ApiModelProperty("用药周期")
    private Double drugCycle;

    @ApiModelProperty("用药周期单位")
    private String drugCycleUnit;
}
