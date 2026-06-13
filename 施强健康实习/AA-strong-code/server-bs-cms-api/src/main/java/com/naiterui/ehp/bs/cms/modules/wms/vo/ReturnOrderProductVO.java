package com.naiterui.ehp.bs.cms.modules.wms.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
@ApiModel(description = "商品退款明细")
public class ReturnOrderProductVO implements Serializable {

    private static final long serialVersionUID = 1965125238050057446L;

    @ColumnWidth(20)
    @ExcelProperty(value = "售后单号" )
    @ApiModelProperty(value = "售后单号")
    private String salesSn;

    @ColumnWidth(20)
    @ExcelProperty(value = "订单号")
    @ApiModelProperty(value = "订单号")
    private String orderSn;

    @ColumnWidth(30)
    @ApiModelProperty("sku编号")
    @ExcelProperty(value = "SKU编码" )
    private String skuCode;

    @ColumnWidth(20)
    @ExcelProperty(value = "sku名称" )
    @ApiModelProperty(value = "SKU名称")
    private String skuName;



    @ExcelIgnore
    @ApiModelProperty(value = "互联网医院Id")
    private Integer agencyId;

    @ColumnWidth(25)
    @ExcelProperty(value = "所属互联网医院" )
    @ApiModelProperty(value = "所属互联网医院")
    private String agencyName;

    @ExcelIgnore
    @ApiModelProperty(value = "药店或者药房id")
    private Long wpId;

    @ExcelIgnore
    @ApiModelProperty(value = "类型：0药房，1药店")
    private Integer wpType;

    @ColumnWidth(25)
    @ExcelProperty(value = "所属药房")
    @ApiModelProperty(value = "所属药房/药店")
    private String wpName;

    @ColumnWidth(15)
    @ExcelProperty(value = "商品单价")
    @ApiModelProperty(value = "商品单价")
    private BigDecimal productUnitPrice;

    @ColumnWidth(15)
    @ExcelProperty(value = "退货数量" )
    @ApiModelProperty(value = "退货数量")
    private Integer returnQuantity;

    @ApiModelProperty("应退金额(元)")
    @ExcelProperty(value = "应退金额(元)" )
    private BigDecimal shouldRefund;

    @ColumnWidth(15)
    @ExcelProperty(value = "实退金额(元)")
    @ApiModelProperty(value = "实退金额(元)")
    private BigDecimal returnTotPrice;

    @ColumnWidth(20)
    @ExcelProperty(value = "创建时间" )
    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ColumnWidth(20)
    @ExcelProperty(value = "支付时间" )
    @ApiModelProperty(value = "支付时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date payTime;
    @ExcelIgnore
    private Integer channelType;

    @ColumnWidth(20)
    @ExcelProperty(value = "收款渠道")
    @ApiModelProperty(value = "支付时间")
    private String channelTypeStr;

    @ColumnWidth(20)
    @ExcelProperty(value = "退款时间" )
    @ApiModelProperty(value = "退款时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date refundAt;

    @ColumnWidth(25)
    @ExcelProperty(value = "流水号" )
    @ApiModelProperty(value = "支付流水号")
    private String paySerialNumber;

    @ColumnWidth(20)
    @ExcelProperty(value = "发货时间" )
    @ApiModelProperty(value = "发货时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date sendTime;

    @ColumnWidth(20)
    @ExcelProperty(value = "退货时间" )
    @ApiModelProperty(value = "退货时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date returnedAt;

    @ExcelIgnore
    @ApiModelProperty(value = "售后状态ID")
    private Integer salesStatus;

    @ColumnWidth(15)
    @ExcelProperty(value = "售后状态" )
    @ApiModelProperty(value = "售后状态(0:待收货,1:待退款,2:已退款,3:已取消)")
    private String salesStatusStr;



}

