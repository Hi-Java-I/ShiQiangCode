package com.drstrong.health.order.model.vo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * @author liuqiuyi
 * @date 2023/10/31 16:16
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("订单邮费")
public class OrderPostageDetailVO implements Serializable {
    private static final long serialVersionUID = -2768709450374264133L;

    @ApiModelProperty(value = "店铺ID")
    private Long storeId;

    @ApiModelProperty(value = "订单总邮费(分)")
    private BigDecimal totalSupplierPostageAmount;

    @ApiModelProperty(value = "店铺免邮标识")
    @Builder.Default
    private Boolean storeFreePostageFlag = Boolean.FALSE;

    @ApiModelProperty(value = "店铺供应商邮费详情")
    private List<SupplierPostageDetail> supplierPostageDetailList;

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("供应商邮费详情")
    public static class SupplierPostageDetail implements Serializable {
        private static final long serialVersionUID = 3832135281322600371L;

        @ApiModelProperty(value = "供应商ID")
        private Long supplierId;

        @ApiModelProperty(value = "供应商免邮标识")
        @Builder.Default
        private Boolean supplierFreePostageFlag = Boolean.FALSE;

        @ApiModelProperty(value = "供应商配送邮费(分)")
        private BigDecimal supplierPostageAmount;
    }
}

