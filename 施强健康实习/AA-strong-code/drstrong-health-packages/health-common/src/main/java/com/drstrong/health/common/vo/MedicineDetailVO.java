package com.drstrong.health.common.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public  class MedicineDetailVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("skuId")
    private Long skuId;

    @ApiModelProperty("skuCode")
    private String skuCode;

    @ApiModelProperty("是否中药材")
    private Boolean chineseSkuFlag = Boolean.FALSE;

    @ApiModelProperty("是否协定方")
    private Boolean agreementFlag = Boolean.FALSE;

    @ApiModelProperty("sku名称")
    private String skuName;

    @ApiModelProperty("数量(中药-克)")
    private BigDecimal quantity;

    @ApiModelProperty("联合处方编码")
    private String parentSn;
}
