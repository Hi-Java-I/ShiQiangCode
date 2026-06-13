package com.naiterui.ehp.bs.cms.modules.agency.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel(value = "屏蔽商品列表")
public class PharmacySkuVO implements Serializable {
    private static final long serialVersionUID = -7985793620004665079L;

    @ApiModelProperty(value = "skuId")
    private Long skuId;
    @ApiModelProperty(value = "SKU编码")
    private String skuNumber;
    @ApiModelProperty(value = "商品SKU名称")
    private String skuName;
    @ApiModelProperty(value = "包装规格")
    private String packingSpec;
    @ApiModelProperty(value = "生产企业")
    private String productionEnterprise;
}
