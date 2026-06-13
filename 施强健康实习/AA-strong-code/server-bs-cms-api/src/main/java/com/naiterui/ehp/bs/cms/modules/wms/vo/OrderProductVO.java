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
@ApiModel(description = "商品明细")
public class OrderProductVO implements Serializable {

    private static final long serialVersionUID = 1965125238050057446L;

    @ColumnWidth(20)
    @ExcelProperty(value = "订单号"  )
    @ApiModelProperty(value = "订单号")
    private String orderSn;

    @ColumnWidth(30)
    @ApiModelProperty("sku编号")
    @ExcelProperty(value = "SKU编码")
    private String skuCode;

    @ColumnWidth(30)
    @ExcelProperty(value = "SKU名称"  )
    @ApiModelProperty(value = "SKU名称")
    private String skuName;


    @ExcelIgnore
    @ApiModelProperty(value = "互联网医院Id")
    private Integer agencyId;

    @ColumnWidth(25)
    @ExcelProperty(value = "所属互联网医院"  )
    @ApiModelProperty(value = "所属互联网医院")
    private String agencyName;

    @ExcelIgnore
    @ApiModelProperty(value = "药店或者药房id")
    private Long wpId;

    @ExcelIgnore
    @ApiModelProperty(value = "类型：0药房，1药店")
    private Integer wpType;


    @ColumnWidth(25)
    @ExcelProperty(value = "所属药房/药店"  )
    @ApiModelProperty(value = "所属药房/药店")
    private String wpName;

    @ColumnWidth(15)
    @ExcelProperty(value = "商品单价"  )
    @ApiModelProperty(value = "商品单价")
    private BigDecimal productUnitPrice;

    @ColumnWidth(15)
    @ExcelProperty(value = "购买数量"  )
    @ApiModelProperty(value = "购买数量")
    private Integer productQuantity;

    @ColumnWidth(15)
    @ExcelProperty(value = "商品金额"  )
    @ApiModelProperty(value = "商品金额")
    private BigDecimal productPrice;

    @ExcelProperty(value = "实付"  )
    @ApiModelProperty(value = "实付")
    private BigDecimal realPay;

    @ColumnWidth(20)
    @ExcelProperty(value = "创建时间"  )
    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ColumnWidth(20)
    @ExcelProperty(value = "支付时间"  )
    @ApiModelProperty(value = "支付时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date payTime;
    @ExcelIgnore
    private Integer channelType;
    @ColumnWidth(20)
    @ExcelProperty(value = "收款渠道"  )
    @ApiModelProperty(value = "收款渠道")
    private String channelTypeStr;
    @ColumnWidth(25)
    @ExcelProperty(value = "支付流水号"  )
    @ApiModelProperty(value = "支付流水号")
    private String paySerialNumber;

    @ColumnWidth(25)
    @ExcelProperty(value = "发票编号"  )
    @ApiModelProperty(value = "发票编号")
    private String invoiceNum;
    @ColumnWidth(20)
    @ExcelProperty(value = "发货时间"  )
    @ApiModelProperty(value = "发货时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date sendTime;

    @ExcelIgnore
    @ApiModelProperty(value = "是否退货 0：未退货 1：退货中 2：已退货")
    private Integer returned;

    @ExcelIgnore
    @ApiModelProperty(value = "订单状态ID")
    private Integer orderStatus;

    @ColumnWidth(15)
    @ExcelProperty(value = "订单状态" )
    @ApiModelProperty(value = "订单状态(1:待付款,2:待审核,3:订单审核完成,4:库房分配完成,5:药店已接收,6:订单已发货,7:订单已签收,8:已取消)")
    private String orderStatusStr;

}

