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
import java.util.Set;

/**
 * @author liuqiuyi
 * @date 2023/10/31 16:04
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("供应商拆单后子订单详情")
public class SupplierOrderInfo implements Serializable {

    private static final long serialVersionUID = 5022124980819558430L;

    @ApiModelProperty("供应商id")
    private Long supplierId;

    @ApiModelProperty("处方id")
    private Set<Long> recommendIdSet;

    @ApiModelProperty("处方类型")
    private Integer recommendType;

    @ApiModelProperty("处方剂型:1-颗粒剂,2-丸剂")
    private Integer dosageType;

    @ApiModelProperty("协定方实例编码[协定方使用]")
    private String prescriptionSn;

    @ApiModelProperty("处方名称[协定方使用]")
    private String prescriptionName;

    @ApiModelProperty("供应商sku详情")
    private List<SupplierSkuInfo> supplierSkuInfoList;

    @ApiModelProperty("子订单最终总计最新店铺价格(不包含邮费)(分)")
    private BigDecimal storeLatestPrice;

    @ApiModelProperty("子订单最终总计购买价格(不包含邮费)(分)")
    private BigDecimal totalFinalPrice;

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("供应商sku详情")
    public static class SupplierSkuInfo implements Serializable {

        private static final long serialVersionUID = 1166507366050469632L;

        @ApiModelProperty("供应商id")
        private Long supplierId;

        @ApiModelProperty("处方id")
        private Long recommendId;

        @ApiModelProperty("skuID")
        private Long skuId;

        @ApiModelProperty("sku编码")
        private String skuCode;

        @ApiModelProperty("商品类型")
        private Integer productType;

        @ApiModelProperty("sku名称")
        private String skuName;

        @ApiModelProperty("购买数量")
        private Integer quantity;

        @ApiModelProperty(value = "商品图片")
        private List<String> imageUrlList;

        @ApiModelProperty("处方药标识 1-处方药 2-OTC")
        private Integer rx;

        @ApiModelProperty("店铺最新价格(不包含活动价)")
        private Long storeLatestPrice;

        @ApiModelProperty("sku最终价格")
        private Long finalPrice;

        @ApiModelProperty(value = "商品是否命中套餐")
        private Boolean packageFlag;

        @ApiModelProperty("商品最终购买总价格(单位分")
        private Long totalFinalPrice;

        @ApiModelProperty("商品店铺最新总价格(不包含活动价)(分)")
        private Long totalStoreLatestPrice;
    }
}
