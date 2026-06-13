package com.drstrong.health.order.model.old;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * <pre>
 *     下单提交返回数据
 * </pre>
 *
 * @author wangzehao
 * @date 2019-01-10 14:20
 * @since 1.0.0
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "MallPlaceOrderVO", description = "下单提交返回数据")
public class MallPlaceOrderVO implements java.io.Serializable {

    private static final long serialVersionUID = -7530795355064888569L;

    /**
     * 订单编号
     */
    @ApiModelProperty(value = "订单号,此字段用于调用支付接口")
    private Long orderId;

    /**
     * 订单编号
     */
    @ApiModelProperty(value = "订单编号,此字段用于调用支付接口")
    private String orderSn;
    
    @ApiModelProperty(value = "订单总金额")
    private Integer totalAmount;

    @ApiModelProperty(value = "应付金额")
    private Integer realPay;

    @ApiModelProperty(value = "互联网医院id")
    private Integer agencyId;

    @ApiModelProperty(value = "订单总金额(分)")
    private BigDecimal totalAmountFen;

    @ApiModelProperty(value = "应付金额(分)")
    private BigDecimal realPayFen;
}
