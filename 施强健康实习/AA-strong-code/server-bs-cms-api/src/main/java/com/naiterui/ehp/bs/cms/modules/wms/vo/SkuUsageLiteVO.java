package com.naiterui.ehp.bs.cms.modules.wms.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author guoyongxiang
 * @date 2020/6/23 11:05
 * @since 1.0.0
 */
@Data
public class SkuUsageLiteVO {

    @ApiModelProperty(value = "skuId")
    private Long skuId;

    @ApiModelProperty(value = "商品编码")
    private String number;

    @ApiModelProperty(value = "SKU编码")
    private String skuNumber;

    @ApiModelProperty(value = "sku名称")
    private String skuName;

    @ApiModelProperty(value = "是否设置用法用量")
    private Boolean isSet;

    @ApiModelProperty(value = "药品属性Id")
    private Integer medicineAttributeId;
   
    @ApiModelProperty(value = "药品属性Str")
    private String medicineAttributeStr;
}
