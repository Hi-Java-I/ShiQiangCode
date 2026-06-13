package com.drstrong.health.order.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName OrderMedicationRecomDrugCycleVO
 * @Description
 * @Author xuchenkang
 * @Date 2025/3/15 17:03
 */
@Data
public class OrderMedicationRecomDrugCycleVO implements Serializable {
    private static final long serialVersionUID = 202503151703523523L;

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
