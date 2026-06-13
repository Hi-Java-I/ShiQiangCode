package com.naiterui.ehp.bs.cms.modules.wms.vo;

import lombok.Data;

import io.swagger.annotations.ApiModelProperty;

/**
 * @author guoyongxiang
 * @date 2020/6/23 13:32
 * @since 1.0.0
 */
@Data
public class UsageVO {

    /**
     * 用药周期（几月、几日 、几小时:有0.5的情况）
     */
    @ApiModelProperty(value = "用药频次-用药周期（几月、几日 、几小时）")
    private Double dosageCycle;

    /**
     * 用药周期单位（单位：日、隔日、小时、周、月等）
     */
    @ApiModelProperty(value = "用药频次-用药周期单位（单位：日、隔日、小时、周、月等）")
    private String dosageCycleUnit;

    /**
     * 用药频次:有若干次的情况
     */
    @ApiModelProperty(value = "用药频次-频次数量")
    private Integer dosageCount;

    /**
     * 服用剂量：每次几片,几毫克,几粒等等:有适量的情况
     */
    @ApiModelProperty(value = "用药数量（每次几片,几毫克,几粒等等）")
    private String eachDosageCount;

    /**
     * 服用单位
     */
    @ApiModelProperty(value = "用药单位")
    private String eachDoseUnit;

    /**
     * 服用时间
     */
    @ApiModelProperty(value = "用药时间")
    private String usageTime;

    /**
     * 服用方式
     */
    @ApiModelProperty(value = "用药方式")
    private String usageMethod;

    /**
     * 最小规格包装数（如：一盒有多少片 ）
     */
    @ApiModelProperty(value = "用药单位规格-数量（最小规格包装数（如：一盒有多少片 ））")
    private Double packagSpec;

    @ApiModelProperty(value = "用药周期")
    private Integer medicationCycle;
}
