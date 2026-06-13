package com.naiterui.ehp.bs.cms.modules.wms.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author guoyongxiang
 * @date 2020/6/28 10:49
 * @since 1.0.0
 */
@Data
public class UsageBO {


    private Long skuId;
    /**
     * 用药周期（几月、几日 、几小时:有0.5的情况）
     * 注意：这里实际上为用药频次的每XX天！！！不知道为啥这里叫用药周期
     */
    private Double dosageCycle;

    /**
     * 用药周期单位（单位：日、隔日、小时、周、月等）
     * 注意：这里实际上为用药频次的每XX天！！！不知道为啥这里叫用药周期
     */
    private String dosageCycleUnit;

    /**
     * 用药频次:有若干次的情况
     */
    private Integer dosageCount;

    /**
     * 服用剂量：每次几片,几毫克,几粒等等:有适量的情况
     */
    private String eachDosageCount;

    /**
     * 服用单位
     */
    private String eachDoseUnit;

    /**
     * 服用时间
     */
    private String usageTime;

    /**
     * 服用方式
     */
    private String usageMethod;

    /**
     * 最小规格包装数（如：一盒有多少片 ）
     */
    private Double packagSpec;

    @ApiModelProperty(value = "用药周期")
    private Integer medicationCycle;

}
