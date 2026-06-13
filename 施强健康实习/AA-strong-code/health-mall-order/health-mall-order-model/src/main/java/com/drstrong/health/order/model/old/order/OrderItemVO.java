package com.drstrong.health.order.model.old.order;

import cn.hutool.core.util.NumberUtil;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 订单商品VO
 *
 * @author guoyongxiang
 * @date 2019-01-10 20:57
 * @since 1.0.0
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "OrderItemVO", description = "西药订单商品详情")
public class OrderItemVO implements java.io.Serializable {

    private static final long serialVersionUID = -164131378224147369L;
    @ApiModelProperty(value = "商品ID")
    private Long productId;

    @ApiModelProperty(value = "sku Id")
    private Long skuId;

    @ApiModelProperty(value = "商品图标")
    private String icon;

    @ApiModelProperty(value = "商品名")
    private String name;

    @ApiModelProperty(value = "商品价格")
    private BigDecimal price;

    @ApiModelProperty(value = "商品数量")
    private Integer quantity;
    /**
     * 处方药标识 1：处方药；2：OTC
     */
    @ApiModelProperty(value = "处方药标识 1：处方药；2：OTC")
    private Integer rx;

    public BigDecimal getPrice() {
        return null != price ? NumberUtil.div(String.valueOf(price), String.valueOf(100), 2) : null;
    }
}
