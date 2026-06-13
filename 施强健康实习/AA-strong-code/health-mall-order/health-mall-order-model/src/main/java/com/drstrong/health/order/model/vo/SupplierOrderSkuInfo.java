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
 * @author huangpeng
 * @description SupplierOrderSkuDetail
 * @since 2023/11/20
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("供应商订单商品详情")
public class SupplierOrderSkuInfo implements Serializable {

    private static final long serialVersionUID = 1122124980819558430L;

    @ApiModelProperty("供应商id")
    private Long supplierId;

    @ApiModelProperty("处方类型(协定方也展示成中药类型)")
    private Integer recommendType;

    @ApiModelProperty("库房商品详情信息(西药+健康用品)")
    private List<SupplierSkuDetail> supplierSkuDetailList;

    @ApiModelProperty("库房商品详情信息(中药)")
    private List<SupplierChineseSkuDetail> supplierChineseSkuDetailList;

    @ApiModelProperty("库房商品详情信息(虚拟商品信息)")
    private List<SupplierSkuDetail> virtualGoodsInfoList;

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("供应商sku详情(中药)")
    public static class SupplierChineseSkuDetail implements Serializable {

        private static final long serialVersionUID = 992212498019558430L;

        @ApiModelProperty("处方名称[协定方使用]")
        private String prescriptionName;

        @ApiModelProperty("中药默认展示图片")
        private String chineseDefaultImage;

        @ApiModelProperty("协定方预计发货时间提醒消息")
        private String agreementDeliveryMessage;

        @ApiModelProperty("协定方预计发货时间提醒消息详情")
        private String agreementDeliveryDetailMessage;

        @ApiModelProperty("处方id")
        private Long recommendId;

        @ApiModelProperty("处方类型(协定方|协定方)")
        private Integer recommendType;

        @ApiModelProperty("最终价格(元)")
        private BigDecimal totalPayAmount;
    }

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("供应商sku详情(西药+健康用品+虚拟商品)")
    public static class SupplierSkuDetail implements Serializable {

        private static final long serialVersionUID = 1122124978881558430L;

        @ApiModelProperty("处方id")
        private Long recommendId;

        @ApiModelProperty("skuID")
        private Long skuId;

        @ApiModelProperty("商品类型")
        private Integer productType;

        @ApiModelProperty("sku编码")
        private String skuCode;

        @ApiModelProperty("sku名称")
        private String skuName;

        @ApiModelProperty("单个sku实付价格(元)|表示虚拟商品时为sku总价|中药为处方价格")
        private BigDecimal oneSkuPayAmount;

        @ApiModelProperty("购买数量")
        private Integer quantity;

        @ApiModelProperty(value = "商品图片")
        private List<String> imageUrlList;

        @ApiModelProperty("处方药标识 1-处方药 2-OTC")
        private Integer rx;
    }
}
