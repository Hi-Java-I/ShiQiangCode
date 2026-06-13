package com.drstrong.health.common.dto.prescription;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "用法用量", description = "用法用量DTO")
public class UsageDosageDTO implements Serializable {

    private static final long serialVersionUID = 4411320095806184386L;

    @ApiModelProperty(value = "用药频次")
    @NotBlank(message = "用药频次不能为空")
    private String medicationFrequency;

    @ApiModelProperty(value = "用药频次备注")
    private String medicationFrequencyRemark;

    @ApiModelProperty(value = "用药频次值")
    private Double frequencyValue;

    @ApiModelProperty(value = "用药数量(单位)")
    private Double useQuantity;

    @ApiModelProperty(value = "用药数量备注")
    private String useQuantityUnitRemark;

    @ApiModelProperty(value = "用药数量str")
    private String useQuantityStr;

    @ApiModelProperty(value = "用药数量(单位)")
    private String useQuantityUnit;

    @ApiModelProperty(value = "用药周期")
    private Double cycle;

    @ApiModelProperty(value = "用药周期单位")
    private String cycleUnit;

    @ApiModelProperty(value = "规格值")
    private Double specValue;

    @ApiModelProperty(value = "规格单位")
    private String specUnit;

    @ApiModelProperty(value = "用药方式")
    @NotBlank(message = "用药方式不能为空")
    private String usageMethod;

    @ApiModelProperty(value = "用药方式备注")
    private String usageMethodRemark;

    @ApiModelProperty(value = "用药时间")
    @NotBlank(message = "用药时间不能为空")
    private String usageTime;

    @ApiModelProperty(value = "用药时间备注")
    private String usageTimeRemark;
}
