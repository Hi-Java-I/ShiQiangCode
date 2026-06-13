package com.naiterui.ehp.bs.cms.modules.wms.vo;

import lombok.Data;

import io.swagger.annotations.ApiModelProperty;

/**
 * @author guoyongxiang
 * @date 2020/6/23 11:29
 * @since 1.0.0
 */
@Data
public class SkuUsageLiteParamVO {

    @ApiModelProperty(value = "商品编码")
    private String number;

    @ApiModelProperty(value = "SKU编码")
    private String skuNumber;

    @ApiModelProperty(value = "sku名称")
    private String skuName;

    @ApiModelProperty(value = "是否设置用法用量")
    private Boolean isSet;
}
