package com.naiterui.ehp.bs.cms.modules.pharmacy.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 三方药店出库明细
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class DeliveryVO {

    @ApiModelProperty(value = "ID")
    private Long id;

    @ApiModelProperty(value = "出库时间")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date deliveryTime;

    @ApiModelProperty(value = "订单编号")
    private String orderSn;

    @ApiModelProperty(value = "商品名称")
    private String skuName;

    @ApiModelProperty(value = "商品SKU码")
    private String skuNumber;

    @ApiModelProperty(value = "出库数量")
    private Integer num;

    @ApiModelProperty(value = "三方药店ID（必填）")
    private Long pharmacyId;

}


