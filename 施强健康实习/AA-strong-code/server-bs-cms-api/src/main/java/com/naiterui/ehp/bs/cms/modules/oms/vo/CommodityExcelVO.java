package com.naiterui.ehp.bs.cms.modules.oms.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class CommodityExcelVO implements java.io.Serializable {

    private static final long serialVersionUID = 1965125238050057446L;
    
    @ColumnWidth(19)
    @ExcelProperty(value = "订单号", index = 0 )
    private String orderSn;

    @ExcelProperty(value = "用户ID", index = 1)
    private Long userId;

    @ExcelProperty(value = "收货人", index = 2)
    private String receiver;
    /**
     * 是否退货 0：未退货 1：退货中 2：已退货
     */
    @ExcelIgnore
    private Integer returned;
    @ColumnWidth(12)
    @ExcelProperty(value = "商品总价", index = 3)
    private String totalAmount;

    @ExcelProperty(value = "配送费", index = 4)
    private String freight;

    @ExcelProperty(value = "实付", index = 5)
    private String realPay;

    /**
     * 订单状态Id(1:待付款,2:待发货,3:已发货,4:已完成,5:已取消,6:退货中,7:已退货,8:已关闭)
     */
    @ExcelIgnore
    private Integer orderStatus;
    @ExcelIgnore
    private Integer channelType;

    @ColumnWidth(12)
    @ExcelProperty(value = "收款渠道", index = 6)
    private String channelTypeStr;

    @ColumnWidth(12)
    @ExcelProperty(value = "订单状态", index = 7)
    private String orderStatusStr;
    /**
     * 支付状态Id(0:未支付,1:已支付,2:退款)
     */
    @ExcelIgnore
    private Integer payStatus;


    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ColumnWidth(20)
    @ExcelProperty(value = "创建时间", index = 8)
    private Date createdAt;
    @ColumnWidth(12)
    @ExcelProperty(value = "支付状态", index = 9)
    private String payStatusStr;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ColumnWidth(20)
    @ExcelProperty(value = "支付时间", index = 10)
    private Date payTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ColumnWidth(20)
    @ExcelProperty(value = "发货时间", index = 11)
    private Date sendTime;
    /**
     * 开票正票票状态
     */
    @ExcelIgnore
    private Integer invoiceStatus;
    @ColumnWidth(12)
    @ExcelProperty(value = "发票状态", index = 12)
    private String invoiceStatusStr;

    @ExcelProperty(value = "退款金额", index = 13)
    private String salesPay;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ColumnWidth(20)
    @ExcelProperty(value = "退款时间", index = 14)
    private Date refundAt;

}

