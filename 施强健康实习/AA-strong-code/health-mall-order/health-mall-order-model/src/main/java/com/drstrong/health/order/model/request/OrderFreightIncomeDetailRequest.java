package com.drstrong.health.order.model.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @author huangpeng
 * @description OrderFreightIncomeDetailRequest
 * @since 2023/12/21
 */
@Data
@ApiModel("订单运费收入明细请求体")
public class OrderFreightIncomeDetailRequest extends PageRequestVO implements Serializable {

    @ApiModelProperty("订单号")
    private String orderSn;

    @ApiModelProperty("支付流水号")
    private String payTransactionId;

    @ApiModelProperty("店铺ID")
    private Integer storeId;

    @ApiModelProperty("供应商ID")
    private Integer suppllierId;

    @ApiModelProperty("收款渠道")
    private Integer payChannelType;

    @ApiModelProperty("订单类型")
    private Integer orderType;

    @ApiModelProperty("订单创建开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createStartTime;

    @ApiModelProperty("订单创建结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createEndTime;

    @ApiModelProperty("支付开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date payStartTime;

    @ApiModelProperty("支付结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date payEndTime;
}
