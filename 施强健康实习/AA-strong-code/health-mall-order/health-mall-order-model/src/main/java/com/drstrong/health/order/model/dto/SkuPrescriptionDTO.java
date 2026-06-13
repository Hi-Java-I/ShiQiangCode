package com.drstrong.health.order.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

@ApiModel("sku处方信息")
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class SkuPrescriptionDTO implements Serializable {
    private static final long serialVersionUID = -8316015031357283277L;

    @ApiModelProperty("orderSn")
    private String orderSn;

    @ApiModelProperty("SKU_CODE")
    private String skuCode;

    @ApiModelProperty("skuId")
    private Long skuId;

    @ApiModelProperty("中药/西药处方编号")
    private String prescriptionSn;

    @ApiModelProperty("中药/西药处方ID")
    private Long prescriptionId;

    @ApiModelProperty("不含运费，商品经过优惠后(目前没有优惠券，就是售价)的实付价格（分）,中药——数量*每克单价；西药——数量*单价")
    private BigDecimal payAmount;

    @ApiModelProperty("实退金额")
    private BigDecimal returnPrice;

    private Integer businessType;
}
