package com.drstrong.health.order.model.vo;

import com.drstrong.health.order.model.old.order.OrderReceiverVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @ClassName: OrderLogisticsDetailVO
 * @Author:fant
 * @Description: 订单物流信息对象
 * @Date:Create in 20:27 2021/12/2
 * @version: v1.0
 */
@Accessors(chain = true)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("订单物流信息对象")
public class OrderLogisticsInfoVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("订单ID")
    private Long orderId;

    @ApiModelProperty("订单编号")
    private String orderSn;

    @ApiModelProperty("订单类型")
    private Integer orderType;

    /**
     * 西药/中成药/健康用品订单展示 sku名称
     * 协定方 展示 协定方名称
     * 中药处方 展示 中药处方
     */
    @ApiModelProperty("订单商品信息")
    private List<OrderSkuInfo> skuInfoList;

    @ApiModelProperty("物流公司")
    private String logisticsCompanyName;

    @ApiModelProperty("运单号码")
    private String deliveryId;

    @ApiModelProperty("物流路由列表")
    private List<OrderRouteInfo> orderRouteInfoList;

    @ApiModelProperty("收货信息")
    private OrderReceiverVO orderReceiverVO;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class OrderRouteInfo implements Serializable {

        @ApiModelProperty("物流状态")
        private Integer status;

        @ApiModelProperty("物流状态名称")
        private String statusName;

        @ApiModelProperty("路由信息")
        private String content;

        @ApiModelProperty("创建时间")
        private Date createdAt;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class OrderSkuInfo implements Serializable {

        @ApiModelProperty("订单商品名称")
        private String skuName;

        @ApiModelProperty("商品图片")
        private String url;

        @Deprecated
        @ApiModelProperty("商品价格(中药+协定方为处方价格，西药为订单商品单价)")
        private BigDecimal skuPrice;

        @ApiModelProperty("商品数量")
        private Long quantity;
    }
}
