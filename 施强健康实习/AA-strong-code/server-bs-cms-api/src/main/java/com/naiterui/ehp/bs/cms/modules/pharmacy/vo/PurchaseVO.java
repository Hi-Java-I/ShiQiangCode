package com.naiterui.ehp.bs.cms.modules.pharmacy.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 三方药店入库明细
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class PurchaseVO {

    @ApiModelProperty(value = "ID")
    private Long id;

    @ApiModelProperty(value = "入库时间")
    private String createTime;

    @ApiModelProperty(value = "采购单编号")
    private String orderNumber;

    @ApiModelProperty(value = "商品名称")
    private String skuName;

    @ApiModelProperty(value = "商品SKU码")
    private String skuNumber;

    @ApiModelProperty(value = "入库数量")
    private Integer num;

    @ApiModelProperty(value = "三方药店ID（必填）")
    private Long pharmacyId;

}


