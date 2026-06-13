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
 * @description OrderAbnormalSkuInfo
 * @since 2023/11/20
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("供应商订单异常商品详情")
public class OrderAbnormalSkuInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("处方id")
    private Long recommendId;

    @ApiModelProperty("处方笺编号")
    private String recommendSerialNumber;

    @ApiModelProperty("处方类型")
    private Integer recommendType;

    @ApiModelProperty("skuID")
    private Long skuId;

    @ApiModelProperty("sku编码")
    private String skuCode;

    @ApiModelProperty("sku名称|协定方名称")
    private String skuName;

    @Deprecated
    @ApiModelProperty("单个sku店铺商品价格|表示虚拟商品时为sku总价")
    private Long productAmount;

    @Deprecated
    @ApiModelProperty("单个sku实付价格|表示虚拟商品时为sku总价")
    private Long oneSkuPayAmount;

    @ApiModelProperty("购买数量")
    private Integer quantity;

    @ApiModelProperty("处方剂型:1-颗粒剂,2-丸剂")
    private Integer dosageType;

    @ApiModelProperty("中药默认展示图片")
    private String chineseDefaultImage;

    @ApiModelProperty("协定方编码")
    private String prescriptionSn;

    @ApiModelProperty("商品图片")
    private List<String> imageUrlList;

    @ApiModelProperty("处方药标识 1-处方药 2-OTC")
    private Integer rx;

    @ApiModelProperty("商品是否命中套餐")
    @Builder.Default
    private Boolean packageFlag = Boolean.FALSE;

    @ApiModelProperty("商品最终购买单价(单位分)")
    private Long finalPrice;

    @ApiModelProperty("商品最终购买总价格(单位分)")
    private Long totalFinalPrice;

    @ApiModelProperty("商品店铺最新总价格(不包含活动价)(单位分)")
    private Long totalStoreLatestPrice;

    @ApiModelProperty("订单异常信息")
    private List<OrderErrorInfo> orderErrorInfoList;

    @ApiModelProperty("错误信息")
    private String errorMessage;

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("异常信息")
    public static class OrderErrorInfo implements Serializable {

        @ApiModelProperty("错误类型")
        private Integer errorType;

        @ApiModelProperty("错误商品名称")
        private String errorName;

    }
}
