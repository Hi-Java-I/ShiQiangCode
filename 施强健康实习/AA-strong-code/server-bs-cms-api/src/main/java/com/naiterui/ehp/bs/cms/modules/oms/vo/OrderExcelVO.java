package com.naiterui.ehp.bs.cms.modules.oms.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class OrderExcelVO implements java.io.Serializable {

    private static final long serialVersionUID = 1965125238050057446L;
    
    @ColumnWidth(19)
    @ExcelProperty(value = "订单号", index = 0 )
    private String orderSn;

    @ExcelProperty(value = "用户ID", index = 1)
    private Long userId;

    @ExcelProperty(value = "用户名", index = 2)
    private String userName;

    @ExcelProperty(value = "收件人姓名", index = 3)
    private String receiver;

    @ExcelProperty(value = "医生名", index = 4)
    private String doctorName;

    @ExcelProperty(value = "医生ID", index = 5)
    private String docId;

    @ColumnWidth(13)
    @ExcelProperty(value = "所属互联网医院", index = 6)
    private String agencyName;

    @ColumnWidth(13)
    @ExcelProperty(value = "所属药房", index = 7)
    private String wpName;
    
    @ColumnWidth(12)
    @ExcelProperty(value = "商品总价", index = 8)
    private String totalAmount;

    @ExcelProperty(value = "配送费", index = 9)
    private String freight;

    @ExcelProperty(value = "优惠券", index = 10)
    private String couponPay;

    @ExcelProperty(value = "实付", index = 11)
    private String realPay;

    @ColumnWidth(30)
    @ExcelProperty(value = "流水号", index = 12)
    private String channelTradeSn;

    @ExcelIgnore
    private Integer channelType;
    @ColumnWidth(12)
    @ExcelProperty(value = "收款渠道", index = 13)
    private String channelTypeStr;
    /**
     * 订单状态Id(1:待付款,2:待发货,3:已发货,4:已完成,5:已取消,6:退货中,7:已退货,8:已关闭)
     */
    @ExcelIgnore
    private Integer orderStatus;
    /**
     * 是否退货 0：未退货 1：退货中 2：已退货
     */
    @ExcelIgnore
    private Integer returned;

    @ColumnWidth(12)
    @ExcelProperty(value = "订单状态", index = 14)
    private String orderStatusStr;
    /**
     * 开票正票票状态
     */
    @ExcelIgnore
    private Integer invoiceStatus;
    @ColumnWidth(12)
    @ExcelProperty(value = "发票状态", index = 15)
    private String invoiceStatusStr;

    /**
     * 支付状态Id(0:未支付,1:已支付,2:退款)
     */
    @ExcelIgnore
    private Integer payStatus;

    @ColumnWidth(12)
    @ExcelProperty(value = "支付状态", index = 16)
    private String payStatusStr;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ColumnWidth(20)
    @ExcelProperty(value = "创建时间", index = 17)
    private Date createdAt;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ColumnWidth(20)
    @ExcelProperty(value = "支付时间", index = 18)
    private Date payTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ColumnWidth(20)
    @ExcelProperty(value = "发货时间", index = 19)
    private Date sendTime;

    /**
     * 退款总额(元)
     */
    @ExcelProperty(value = "退款总额", index = 20)
    private BigDecimal salesPay;
    /**
     * 退款时间
     */
    @ColumnWidth(20)
    @ExcelProperty(value = "退款时间", index = 21)
    private Date refundAt;

    /**
     * 处方类型(1 西医处方 2 中医处方)
     */
    @ExcelIgnore
    private Integer recomType;

    @ColumnWidth(12)
    @ExcelProperty(value = "处方类型", index = 22)
    private String recomTypeStr;
    
    @ExcelProperty(value = "处方ID", index = 23)
    private Long recomId;
    
    

}

