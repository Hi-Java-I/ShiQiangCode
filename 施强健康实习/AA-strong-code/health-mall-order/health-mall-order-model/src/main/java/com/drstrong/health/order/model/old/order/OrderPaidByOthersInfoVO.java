package com.drstrong.health.order.model.old.order;

import com.drstrong.health.order.model.response.order.OrderDetailInfoVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author huangpeng
 * @description
 * @since 2023/11/11
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "订单他人代付详情")
public class OrderPaidByOthersInfoVO implements Serializable {

    @ApiModelProperty(value = "订单ID")
    private Long orderId;

    @ApiModelProperty(value = "患者ID")
    private Long ucPatientId;

    @ApiModelProperty(value = "发起人")
    private String createdBy;

    @ApiModelProperty(value = "头像地址")
    private String headUrl;

    @ApiModelProperty(value = "订单号")
    private String orderSn;

    @ApiModelProperty(value = "下单时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date orderTime;

    @ApiModelProperty(value = "订单状态:1-待付款,2-待发货,3-待收货,4-已完成,5-已取消 ")
    private Integer orderStatus;

    @ApiModelProperty(value = "是否支付 true-已支付 false-未支付")
    private Boolean payStatus;

    @ApiModelProperty(value = "订单状态名")
    private String orderStatusName;

    @ApiModelProperty(value = "订单实付金额(分)")
    private BigDecimal realPayAmount;

    @ApiModelProperty(value = "订单邮费(分)")
    private BigDecimal deliveryAmount;

    @ApiModelProperty(value = "支付信息")
    private OrderPayInfoVO orderPayInfoVO;

    @ApiModelProperty(value = "商品数量")
    private Integer itemQuantity;

    @ApiModelProperty(value = "剩余时间(单位秒)为负表示已超时")
    private Long timeLeft;

    @ApiModelProperty(value = "商品列表")
    private List<OrderDetailInfoVO> orderDetailInfoVOList;
}
