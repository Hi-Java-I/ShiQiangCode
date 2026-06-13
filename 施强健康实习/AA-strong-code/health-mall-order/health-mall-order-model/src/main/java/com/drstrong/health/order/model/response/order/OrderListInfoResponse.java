package com.drstrong.health.order.model.response.order;

import com.fasterxml.jackson.annotation.JsonFormat;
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
 * @description OrderDetailResponse
 * @since 2023/11/21
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel("订单列表信息(待付款订单详情是虚拟父订单维度｜其他为子订单维度)")
public class OrderListInfoResponse implements Serializable {

    public static final String ORDER_AUTO_CANCEL_TIPS = "1小时内未付款,订单将自动取消";

    @ApiModelProperty("订单编号[未支付情况下为虚拟父订单编号]")
    private String orderSn;

    @ApiModelProperty("订单创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createdAt;

    @ApiModelProperty("医药费(订单商品实付价格)(元)")
    private BigDecimal productAmount;

    @ApiModelProperty("支付总金额(元)")
    private BigDecimal payTotalAmount;

    @ApiModelProperty("运费金额(元)")
    private BigDecimal deliveryAmount;

    @ApiModelProperty("问诊费(元)")
    private BigDecimal consultationFee;

    @Deprecated
    @ApiModelProperty("优惠金额(元)")
    @Builder.Default
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @ApiModelProperty("订单状态")
    private Integer orderStatus;

    @ApiModelProperty("订单状态名称")
    private String orderStatusName;

    @ApiModelProperty("提示")
    private String tips;

    @ApiModelProperty("是否有售后单")
    @Builder.Default
    private Boolean hasPostsale = Boolean.FALSE;

    @ApiModelProperty("是否展示发票按钮")
    @Builder.Default
    private Boolean hideInvoice = Boolean.TRUE;

    @ApiModelProperty("订单列表明细信息")
    private List<OrderDetailInfoVO> orderDetailInfoVOList;

    @ApiModelProperty("供应商订单点评内容")
    private String reviewContent;
}
