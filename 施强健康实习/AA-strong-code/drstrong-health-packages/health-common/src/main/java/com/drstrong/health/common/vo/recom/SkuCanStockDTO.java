package com.drstrong.health.common.vo.recom;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("sku可用库存返回值")
public class SkuCanStockDTO implements Serializable {
    private static final long serialVersionUID = -6220783287775038055L;

    @ApiModelProperty("sku编码")
    private String skuCode;

    @ApiModelProperty("供应商ID")
    private Long supplierId;

    @ApiModelProperty("供应商名称")
    private String supplierName;

    @ApiModelProperty("成本价(单位:分)")
    private Long costPrice;

    @ApiModelProperty("库存类型:0:实物 1:无限 2：虚拟")
    private Integer stockType;

    @ApiModelProperty("可销虚拟库存(中药毫克)[virtualQuantity - takeUpQuantity - willQuantity]")
    private Long availableQuantity;

    @ApiModelProperty("预占库存数量(中药毫克)")
    private Long willQuantity;

    @ApiModelProperty("占用库存(中药毫克)")
    private Long takeUpQuantity;

    @ApiModelProperty("可销虚拟库存(中药毫克)")
    private Long virtualQuantity;
}
