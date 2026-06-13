package com.drstrong.health.order.model.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @ClassName: OperationOrderDetailInfoVO
 * @Author:fant
 * @Description: 运营平台订单明细对象
 * @Date:Create in 14:38 2021/12/3
 * @version: v1.0.0
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Deprecated
@ApiModel("运营平台订单明细对象")
public class CmsOrderDetailInfoVO extends CmsOrderBaseInfoVO implements Serializable {
    private static final long serialVersionUID = 4498882551436892410L;

    @ApiModelProperty("订单收货地址")
    private OrderAddressVO orderAddressVO;

    @ApiModelProperty("订单类型")
    private Integer orderType;

    @ApiModelProperty("下单用户ID")
    private Long userId;

    @ApiModelProperty("供应商ID")
    private Long supplierId;

    @ApiModelProperty("订单结束时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime completedTime;

    @ApiModelProperty("订单备注")
    private String orderRemark;

    @ApiModelProperty("药房点评")
    private String reviewContent;

    @ApiModelProperty("支付流水号")
    private String payTransactionId;

    @ApiModelProperty("支付状态")
    private Integer payStatus;

    @ApiModelProperty("支付状态名称")
    private String payStatusName;

    @ApiModelProperty("该订单的总价格")
    private BigDecimal orderTotalAmount;

    @ApiModelProperty("支付方式:1微信支付")
    private Integer payType;

    @ApiModelProperty("收款渠道：1：微信，2，宁波银行")
    private Integer payChannel;

    @ApiModelProperty("商品信息")
    private List<CmsOrderProductVO> productVOList;

    @ApiModelProperty("物流公司")
    private String logisticsCompanyName;

    @ApiModelProperty("物流单号")
    private String deliveryId;

    @ApiModelProperty("发票代码")
    private String invoiceCode;

    @ApiModelProperty("发票编号")
    private String invoiceNum;

    @ApiModelProperty("申请时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime invoiceApplyTime;

    @ApiModelProperty("开票时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime invoiceTime;

    @ApiModelProperty("售后信息")
    private List<CmsOrderAfterSaleVO> cmsOrderAfterSaleVO;

    @ApiModelProperty("日志信息")
    private List<CmsOrderLogInfoVO> cmsOrderLogInfoVO;

}
