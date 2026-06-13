package com.drstrong.health.order.model.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author huangpeng
 * @description OrderDrugDetailRequest
 * @since 2023/12/15
 */
@Data
@ApiModel("查询订单购买明细请求体")
public class OrderDrugPurchaseDetailRequest extends PageRequestVO implements Serializable {

    @ApiModelProperty("订单号")
    private String orderSn;

    @ApiModelProperty("sku编码")
    private String skuCode;

    @ApiModelProperty("sku名称")
    private String skuName;

    @ApiModelProperty("支付流水号")
    private String payTransactionId;

    @ApiModelProperty("店铺ID")
    private Integer storeId;

    @ApiModelProperty("供应商ID")
    private Integer suppllierId;

    @ApiModelProperty("收款渠道")
    private Integer payChannelType;

    @ApiModelProperty("后台分类ID")
    private Long backCategoryId;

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

    @ApiModelProperty("发货开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date deliveryStartTime;

    @ApiModelProperty("发货结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date deliveryEndTime;

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ApiModelProperty("医生ID集合")
    private List<Long> doctorIds;
}
