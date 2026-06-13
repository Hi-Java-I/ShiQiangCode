package com.naiterui.ehp.bs.cms.modules.wms.vo;

import javax.validation.constraints.NotEmpty;

import lombok.Data;

import io.swagger.annotations.ApiModelProperty;

/**
 * @author guoyongxiang
 * @date 2020/6/23 11:33
 * @since 1.0.0
 */
@Data
public class SkuInfoVO {

    /**
     * 产品编号
     */
    @ApiModelProperty(value = "产品编号")
    private String skuNumber;

    /**
     * 商品名
     */
    @NotEmpty(message = "商品名称不能为null")
    @ApiModelProperty(value = "商品名称")
    private String skuName;

    /**
     * 型剂分类名称
     */
    @ApiModelProperty(value = "型剂分类名称")
    private String agentClassificationName;

    /**
     * 规格
     */
    @ApiModelProperty(value = "规格")
    private String specification;

    /**
     * 外包装单位（盒、瓶。。。）
     */
    @NotEmpty(message = "外包装单位不能为null")
    @ApiModelProperty(value = "外包装单位")
    private String packingUnit;

    /**
     * 最小包装单位（片、粒。。。）
     */
    @NotEmpty(message = "最小包装单位不能为null")
    @ApiModelProperty(value = "最小包装单位")
    private String packingUnitLimit;

    /**
     * 用法用量
     */
    @NotEmpty(message = "用法用量不能为null")
    @ApiModelProperty(value = "用法用量")
    private String usageDosage;

}
