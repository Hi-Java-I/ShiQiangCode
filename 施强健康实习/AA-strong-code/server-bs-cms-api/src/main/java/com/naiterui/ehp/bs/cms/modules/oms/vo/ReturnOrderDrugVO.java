package com.naiterui.ehp.bs.cms.modules.oms.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
@ApiModel(description = "退货药品明细")
public class ReturnOrderDrugVO implements java.io.Serializable {

    @ExcelIgnore
    @ApiModelProperty(value = "处方ID")
    private Long id;

    @ColumnWidth(20)
    @ExcelProperty(value = "售后单号"  )
    @ApiModelProperty(value = "售后单号")
    private String salesSn;

    @ColumnWidth(20)
    @ExcelProperty(value = "订单号" )
    @ApiModelProperty(value = "订单号")
    private String orderSn;
    @ColumnWidth(30)
    @ApiModelProperty("sku编号")
    @ExcelProperty(value = "SKU编码")
    private String skuCode;

    @ColumnWidth(20)
    @ExcelProperty(value = "sku名称" )
    @ApiModelProperty(value = "sku名称")
    private String skuName;

    @ExcelIgnore
    @ApiModelProperty(value = "互联网医院Id")
    private Integer agencyId;

    @ColumnWidth(25)
    @ExcelProperty(value = "所属互联网医院"  )
    @ApiModelProperty(value = "所属互联网医院")
    private String agencyName;

    @ColumnWidth(25)
    @ApiModelProperty(value = "所属药房")
    @ExcelProperty(value = "所属药房" )
    private String wpName;
    
    @ExcelProperty(value = "商品单价" )
    @ApiModelProperty(value = "商品单价")
    private String returnPrice;
    @ExcelIgnore
    private String salePrice;
    @ExcelProperty(value = "退货数量"  )
    @ApiModelProperty(value = "退货数量")
    private String returnQuantity;

    @ExcelProperty(value = "应退金额(元)"  )
    @ApiModelProperty(value = "应退金额(元)")
    private BigDecimal shouldRefund;

    @ExcelProperty(value = "实退金额(元)" )
    @ApiModelProperty(value = "实退金额(元)")
    private String returnTotPrice;

    @ColumnWidth(20)
    @ExcelProperty(value = "创建时间"  )
    @ApiModelProperty(value = "订单时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;


    @ColumnWidth(20)
    @ExcelProperty(value = "支付时间"  )
    @ApiModelProperty(value = "支付时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date payTime;
    @ExcelIgnore
    @ApiModelProperty(value = "支付渠道 1 微信 2 宁波银行")
    private Integer channelType;
    @ExcelProperty(value = "收款渠道"  )
    private String channelTypeStr;
    /**
     * 退款时间
     */
    @ColumnWidth(20)
    @ExcelProperty(value = "退款时间"  )
    @ApiModelProperty(value = "退款时间")
    private String refundAt;


    @ColumnWidth(25)
    @ExcelProperty(value = "流水号"  )
    @ApiModelProperty(value = "支付流水号")
    private String tradeSn;

    @ColumnWidth(20)
    @ExcelProperty(value = "发货时间"  )
    @ApiModelProperty(value = "发货时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date sendTime;
    /**
     * 退货时间
     */
    @ColumnWidth(20)
    @ExcelProperty(value = "退货时间"  )
    @ApiModelProperty(value = "退货时间")
    private String returnedAt;
    @ExcelIgnore
    @ApiModelProperty(value = "处方ID")
    private Long recomId;

    @ExcelProperty(value = "处方类型"  )
    @ApiModelProperty(value = "处方类型 1 西医处方 2 中药处方")
    private String recomTypeStr = "西医处方";
    @ExcelIgnore
    @ApiModelProperty(value = "处方类型 1 西医处方 2 中药处方")
    private Integer recomType;
    @ExcelIgnore
    @ApiModelProperty(value = "售后状态(0:待收货,1:待退款,2:已退款,3:已取消)")
    private Integer salesStatus;
    @ExcelProperty(value = "售后状态"  )
    private String salesStatusStr;
}

