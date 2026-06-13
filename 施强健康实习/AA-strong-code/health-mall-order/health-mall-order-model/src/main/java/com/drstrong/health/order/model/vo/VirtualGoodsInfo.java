package com.drstrong.health.order.model.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@ApiModel("虚拟商品信息")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class VirtualGoodsInfo implements Serializable {

    @ApiModelProperty("虚拟商品编码")
    private String skuCode;

    @ApiModelProperty("数量")
    private Integer quantity;

    @ApiModelProperty("商品类型")
    private Integer productType;

    private Long storeId;

    private Long recommendId;

    @ApiModelProperty("处方编号")
    private String serialNumber;

    private Long price;

    private Long totalPay;
}
