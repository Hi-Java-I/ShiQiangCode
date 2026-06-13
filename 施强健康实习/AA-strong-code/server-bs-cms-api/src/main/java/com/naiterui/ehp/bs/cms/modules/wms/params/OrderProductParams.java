package com.naiterui.ehp.bs.cms.modules.wms.params;

import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel(description = "商品明细入参")
public class OrderProductParams implements Serializable {

    private static final long serialVersionUID = 1965125238050057446L;

    @ApiModelProperty(value = "售后单号")
    private String salesSn;

    @ApiModelProperty(value = "订单号")
    private String orderSn;

    @ApiModelProperty(value = "SKU名称")
    private String skuName;

    @ApiModelProperty("sku编号")
    private String skuCode;

    @ApiModelProperty(value = "支付流水号")
    private String paySerialNumber;

    @ApiModelProperty(value = "互联网医院Id")
    private Integer agencyId;

    @ApiModelProperty(value = "药店或者药房id")
    private Integer wpId;

    @ApiModelProperty(value = "类型：0药房，1药店")
    private Integer wpType;
    @ApiModelProperty(value = "收款渠道 1 微信 2 宁波银行")
    private Integer channelType;
    @ApiModelProperty(value = "查询创建开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String createdTimeFrom;

    @ApiModelProperty(value = "查询创建结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String createdTimeTo;

    @ApiModelProperty(value = "查询支付开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String payTimeFrom;

    @ApiModelProperty(value = "查询支付结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String payTimeTo;

    @ApiModelProperty(value = "查询发货开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String sendTimeFrom;

    @ApiModelProperty(value = "查询发货结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String sendTimeTo;

    @ApiModelProperty(value = "查询退款开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String refundAtFrom;

    @ApiModelProperty(value = "查询退款结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String refundAtTo;

    @ApiModelProperty(value = "查询退货开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String returnedAtFrom;

    @ApiModelProperty(value = "查询退货结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String returnedAtTo;

}

