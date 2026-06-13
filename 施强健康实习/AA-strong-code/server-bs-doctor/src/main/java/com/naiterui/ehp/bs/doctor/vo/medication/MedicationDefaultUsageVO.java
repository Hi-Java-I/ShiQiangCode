package com.naiterui.ehp.bs.doctor.vo.medication;

import java.io.Serializable;

import lombok.Data;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

@Data
@ApiModel(value = "MedicationDefaultUsageVO", description = "药品用法用量默认值")
public class MedicationDefaultUsageVO implements Serializable {

    private static final long serialVersionUID = -4435137203372878812L;
    @ApiModelProperty(value = "药品skuId")
    private Long skuId;

    @ApiModelProperty(value = "默认用量字符串")
    private String dosageStr;

    @ApiModelProperty(value = "几月、几日 、几小时:有0.5的情况 ")
    private Double dosageCycle;

    @ApiModelProperty(value = "单位：日、隔日、小时、周、月等 ")
    private String dosageCycleUnit;

    @ApiModelProperty(value = "次数:有若干次的情况")
    private Integer dosageCount;

    @ApiModelProperty(value = "每次几片,几毫克,几粒等等:有适量的情况")
    private String eachDosageCount;

    @ApiModelProperty(value = "药品单位")
    private String eachDoseUnit;

    @ApiModelProperty(value = "服用时间 ")
    private String usageTime;

    @ApiModelProperty(value = "服用方式 ")
    private String usageMethod;

    @ApiModelProperty(value = "最小规格包装数（如：一盒有多少片 ）")
    private Double packagSpec;

    @ApiModelProperty(value = "药品单位:盒、瓶 ")
    private String quantityUnit;

    @ApiModelProperty("用药周期")
    private Integer medicationCycle;
}
