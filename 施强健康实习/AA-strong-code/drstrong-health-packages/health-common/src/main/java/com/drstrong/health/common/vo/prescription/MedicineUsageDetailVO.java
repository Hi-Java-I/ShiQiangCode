package com.drstrong.health.common.vo.prescription;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author huangpeng
 * @description MedicineUsageDetailVO
 * @since 2024/8/26
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("药品用法用量详情")
@JsonIgnoreProperties(ignoreUnknown = true)
public class MedicineUsageDetailVO implements Serializable {

    private static final long serialVersionUID = -1L;

    @ApiModelProperty("用药数量（每次几片,几毫克,几粒等等）")
    private String eachDosageCount;

    @ApiModelProperty("用药单位")
    private String eachDoseUnit;

    @ApiModelProperty("用药时间")
    private String usageTime;

    @ApiModelProperty("用药方式")
    private String usageMethod;

    @ApiModelProperty("用药频次-用药周期（几月、几日 、几小时）")
    private Integer dosageCycle;

    @ApiModelProperty("用药频次-用药周期单位（单位：日、隔日、小时、周、月等）")
    private String dosageCycleUnit;

    @ApiModelProperty("用药频次-频次数量")
    private Integer dosageCount;

    @ApiModelProperty("用药周期")
    private Integer medicationCycle;

    @ApiModelProperty("用药周期单位")
    private String medicationCycleUnit = "天";

    @ApiModelProperty("包装规格(0.25g*12片*2板/盒)")
    private String packingSpec;

    @ApiModelProperty("外包装单位(盒,瓶)")
    private String packingUnit;

    @ApiModelProperty("最小包装单位(片,粒)")
    private String packingUnitLimit;

    @ApiModelProperty("单位包装规格数量（24）")
    private Integer packingUnitNumber;

    @ApiModelProperty("规格单位")
    private String specUnit;

    @ApiModelProperty("规格值")
    private Integer specValue;

    @ApiModelProperty("规格")
    private String specification;
}
