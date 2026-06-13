package com.drstrong.health.order.model.response.order;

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
 * @description OrderDetailInfoVO
 * @since 2024/3/6
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("订单列表商品明细信息")
public class OrderDetailInfoVO implements Serializable {

    @ApiModelProperty("供应商ID[已支付状态下]｜订单详情展示")
    private Long supplierId;

    /**
     * 中药:显示【中药处方】
     * 协定方：始终展示 协定方名称
     */
    @ApiModelProperty("明细名称")
    @Builder.Default
    private String skuName = "中药处方";

    @ApiModelProperty("中药默认展示图片")
    private String chineseDefaultImage;

    @ApiModelProperty("协定方预计发货时间提醒消息")
    private String agreementDeliveryMessage;

    @ApiModelProperty("协定方预计发货时间提醒消息详情")
    private String agreementDeliveryDetailMessage;

    @ApiModelProperty("sku编码")
    private String skuCode;

    @ApiModelProperty("订单类型")
    private Integer orderType;

    @ApiModelProperty("实付总价格")
    private BigDecimal payAmount;

    @ApiModelProperty("sku实付单价")
    private BigDecimal oneSkuPayAmount;

    @ApiModelProperty("购买数量")
    private Integer quantity;

    @ApiModelProperty(value = "商品图片")
    private String imageUrl;

    @ApiModelProperty(value = "处方药标识:1-处方药,2-OTC")
    private Integer rx;

    @ApiModelProperty("子订单明细信息")
    private List<OrderDetailInfoVO> orderDetailInfoVOList;
}
