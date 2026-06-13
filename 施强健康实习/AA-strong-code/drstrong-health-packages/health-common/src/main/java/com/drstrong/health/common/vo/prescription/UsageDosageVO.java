package com.drstrong.health.common.vo.prescription;

import com.drstrong.health.common.constant.PrescriptionConstant;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "用法用量")
@JsonIgnoreProperties(ignoreUnknown = true)
public class UsageDosageVO implements Serializable {

    private static final long serialVersionUID = 8645140944901315675L;

    @ApiModelProperty(value = "用药频次")
    private String medicationFrequency;

    @ApiModelProperty(value = "用药频次值")
    private Double frequencyValue;

    @ApiModelProperty(value = "用药数量(单位)")
    private Double useQuantity;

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
    private String usageMethod;

    @ApiModelProperty(value = "用药时间")
    private String usageTime;

    @ApiModelProperty(value = "用药方式：0 内服 1 外用")
    private Integer modeFlag;

    @ApiModelProperty(value = "用药方式：内服 外用")
    private String mode;

    @ApiModelProperty(value = "用药频次备注")
    private String medicationFrequencyRemark;

    @ApiModelProperty(value = "用药数量备注")
    private String useQuantityUnitRemark;

    @ApiModelProperty(value = "用药方式备注")
    private String usageMethodRemark;

    @ApiModelProperty(value = "用药时间备注")
    private String usageTimeRemark;

    public Integer getModeFlag() {
        return PrescriptionConstant.useModeList.contains(usageMethod) ? 1 : 0;
    }
}
