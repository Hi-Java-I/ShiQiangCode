package com.naiterui.ehp.bs.cms.modules.oms.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.naiterui.ehp.bs.cms.common.json.Dict;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
@ApiModel(description = "药品明细")
public class OrderDrugVO implements java.io.Serializable {

    private static final long serialVersionUID = 1965125238050057446L;
    @ExcelIgnore
    @ApiModelProperty(value = "处方ID")
    private Long id;
    @ApiModelProperty(value = "售后单号")
    @ExcelIgnore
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
    @ExcelProperty(value = "SKU名称")
    @ApiModelProperty(value = "商品名称")
    private String productName;
    @ExcelIgnore
    @ApiModelProperty(value = "sku名称")
    private String skuName;
    @ExcelIgnore
    private String dmrdName ;
    @ExcelIgnore
    private Integer postsNum;
    @ExcelIgnore
    @ApiModelProperty(value = "互联网医院Id")
    private Integer agencyId;

    @ColumnWidth(25)
    @ExcelProperty(value = "所属互联网医院" )
    @ApiModelProperty(value = "所属互联网医院")
    private String agencyName;

    @ColumnWidth(25)
    @ApiModelProperty(value = "所属药房")
    @ExcelProperty(value = "所属药房/药店" )
    private String wpName;
    
    @ExcelProperty(value = "商品单价"  )
    @ApiModelProperty(value = "商品单价")
    private String productUnitPrice;

    @ExcelProperty(value = "购买数量"  )
    @ApiModelProperty(value = "购买数量")
    private String procuctQuantity;

    @ApiModelProperty(value = "收款渠道 1 微信 2 宁波银行")
    @ExcelIgnore
    private Integer channelType;

    @ExcelProperty(value = "商品金额"  )
    @ApiModelProperty(value = "商品金额")
    private String productPrice;

    @ExcelProperty(value = "实付"  )
    @ApiModelProperty(value = "实付")
    private String realPay;


    @ExcelProperty(value = "成本单价"  )
    @ApiModelProperty(value = "成本单价")
    private String costUnitPrice;

    @ExcelProperty(value = "成本总价"  )
    @ApiModelProperty(value = "成本总价")
    private String totalCost;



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

    @ExcelProperty(value = "收款渠道"  )
    @ApiModelProperty(value = "收款渠道")
    private String channelTypeStr;
    @ColumnWidth(25)
    @ExcelProperty(value = "流水号" )
    @ApiModelProperty(value = "支付流水号")
    private String paySerialNumber;

    @ColumnWidth(25)
    @ExcelProperty(value = "发票编号" )
    @ApiModelProperty(value = "发票编号")
    private String invoiceNum;
    @ColumnWidth(20)
    @ExcelProperty(value = "发货时间"  )
    @ApiModelProperty(value = "发货时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date sendTime;
    @ApiModelProperty(value = "支付流水号")
    @ExcelIgnore
    private String tradeSn;
    @ExcelIgnore
    @ApiModelProperty(value = "处方ID")
    private Long recomId;

    @ExcelIgnore
    @ApiModelProperty(value = "处方类型 1 西医处方 2 中药处方")
    private Integer recomType;
    @ExcelIgnore
    private  Integer returned;
    @ExcelProperty(value = "处方类型"  )
    @ApiModelProperty(value = "处方类型 1 西医处方 2 中药处方")
    private String recomTypeStr = "西医处方";

    @ExcelIgnore
    @ApiModelProperty(value = "订单状态Id(1:待付款,2:待发货,3:已发货,4:已完成,5:已取消,6:退货中,7:已退货,8:已关闭)")
    private Integer orderStatus;

    @ColumnWidth(12)
    @ExcelProperty(value = "订单状态" )
    private String orderStatusStr;


    @ApiModelProperty(value = "中药处方药品详情")
    @ExcelIgnore
    private String medicineDetail;

    @ApiModelProperty(value = "药店或者药房id")
    @ExcelIgnore
    private Long wpId;
    
    @ApiModelProperty(value = "类型：0药房，1药店")
    @ExcelIgnore
    private Integer wpType;
    /**
     * 发货时间
     */
    @ExcelIgnore
    @ApiModelProperty(value = "发货时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String sendTimeFrom;
    /**
     * 发货时间
     */
    @ExcelIgnore
    @ApiModelProperty(value = "发货时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String sendTimeTo;
    /**
     * 支付时间
     */
    @ExcelIgnore
    @ApiModelProperty(value = "支付时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String payTimeFrom;
    /**
     * 支付时间
     */
    @ExcelIgnore
    @ApiModelProperty(value = "支付时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String payTimeTo;
    /**
     * 退款时间
     */
    @ExcelIgnore
    @ApiModelProperty(value = "退款时间")
    private String refundAtFrom;
    /**
     * 退款时间
     */
    @ExcelIgnore
    @ApiModelProperty(value = "退款时间")
    private String refundAtTo;
    /**
     * 退货时间
     */
    @ExcelIgnore
    @ApiModelProperty(value = "退货时间")
    private String returnedAtFrom;
    /**
     * 退货时间
     */
    @ExcelIgnore
    @ApiModelProperty(value = "退货时间")
    private String returnedAtTo;
    @ExcelIgnore
    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String createdAtFrom;
    @ExcelIgnore
    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String createdAtTo;

    @Override
    public String toString() {
        return "OrderDrugVO{" +
                "id=" + id +
                ", orderSn='" + orderSn + '\'' +
                ", productName='" + productName + '\'' +
                ", agencyId=" + agencyId +
                ", agencyName='" + agencyName + '\'' +
                ", productUnitPrice='" + productUnitPrice + '\'' +
                ", procuctQuantity='" + procuctQuantity + '\'' +
                ", productPrice='" + productPrice + '\'' +
                ", createdAt=" + createdAt +
                ", payTime=" + payTime +
                ", paySerialNumber='" + paySerialNumber + '\'' +
                ", sendTime=" + sendTime +
                ", recomId=" + recomId +
                ", recomType=" + recomType +
                ", recomTypeStr='" + recomTypeStr + '\'' +
                ", medicineDetail='" + medicineDetail + '\'' +
                ", wpId=" + wpId +
                ", wpType=" + wpType +
                ", wpName='" + wpName + '\'' +
                '}';
    }
}

