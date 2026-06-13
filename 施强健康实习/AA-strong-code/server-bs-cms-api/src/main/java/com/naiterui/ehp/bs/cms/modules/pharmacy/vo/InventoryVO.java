package com.naiterui.ehp.bs.cms.modules.pharmacy.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 三方药店库存统计
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class InventoryVO {

    @ApiModelProperty(value = "ID")
    private Long id;

    @ApiModelProperty(value = "商品名称")
    private String skuName;

    @ApiModelProperty(value = "商品SKU码")
    private String skuNumber;

    @ApiModelProperty(value = "库存数量")
    private Integer stockNum;

    @ApiModelProperty(value = "未入库数量")
    private Integer notStockNum;

    @ApiModelProperty(value = "入库数量")
    private Integer warehouseNum;

    @ApiModelProperty(value = "出库数量")
    private Integer deliveryNum;

    @ApiModelProperty(value = "三方药店ID（必填）")
    private Long pharmacyId;

}


