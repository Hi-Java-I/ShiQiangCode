package com.drstrong.health.order.model.request;

import com.drstrong.health.order.constants.enums.OrderTypeEnum;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @ClassName: OrderSearchRequest
 * @Author:fant
 * @Description: 运营后台订单搜索请求对象
 * @Date:Create in 20:41 2021/12/2
 * @version: v1.0
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel("运营后台订单搜索请求对象")
@Deprecated
public class OrderSearchRequest extends PageRequestVO implements Serializable {
    private static final long serialVersionUID = -5219430736890384624L;

    /**
     * {@link OrderTypeEnum}
     */
    @ApiModelProperty(value = "订单类型", hidden = true)
    private Integer orderType;

    @ApiModelProperty(value = "订单类型列表")
    private List<Integer> orderTypeList;

    @ApiModelProperty("业务 id,中药订单时为处方 id")
    private Long businessId;

    @ApiModelProperty("订单号")
    private String orderSn;

    @ApiModelProperty("用户id")
    private Long userId;

    @ApiModelProperty("收货人姓名")
    private String receiverName;

    @ApiModelProperty("店铺Id")
    private Long storeId;

    @ApiModelProperty("供应商 id")
    private Long supplierId;

    @ApiModelProperty("支付流水号")
    private String payTransactionId;

    @ApiModelProperty("页面选择的订单子状态,查询时记得转换")
    private Integer orderSubStatus;

    @ApiModelProperty("收货人手机号")
    private String userPhone;

    @ApiModelProperty(value = "系统中的订单状态,仅在查询数据库的时候使用", hidden = true)
    private List<Integer> orderSubStatusList;

    @ApiModelProperty("发票状态")
    private Integer invoiceStatus;

    @ApiModelProperty("订单创建开始时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime orderCreateStartTime;

    @ApiModelProperty("订单创建结束时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime orderCreateEndTime;

    @ApiModelProperty("支付开始时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime payStartTime;

    @ApiModelProperty("支付结束时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime payEndTime;

    @ApiModelProperty("发货开始时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime deliveryStartTime;

    @ApiModelProperty("发货结束时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime deliveryEndTime;

    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("退款时间-开始时间")
    private LocalDateTime refundStartTime;

    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("退款时间-结束时间")
    private LocalDateTime refundEndTime;

}
