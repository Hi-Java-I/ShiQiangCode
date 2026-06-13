package com.naiterui.ehp.bs.cms.modules.mall.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.naiterui.ehp.bs.cms.common.json.Url;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.sub.MedicineDetail;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * <pre>
 *   售后订单表
 * </pre>
 *
 */
@Data
@ApiModel(description = "售后订单表")
public class PostSaleExcelVO implements java.io.Serializable {
    @ExcelIgnore
    private Long postsaleId;
    @ColumnWidth(19)
    @ExcelProperty(value = "售后订单号", index = 0 )
    private String salesSn;
    @ColumnWidth(19)
    @ExcelProperty(value = "订单号", index = 1 )
    private String orderSn;

    @ExcelProperty(value = "仓库", index = 2 )
    private String wpName;

    @ExcelIgnore
    private Integer agencyId;
    @ColumnWidth(19)
    @ExcelProperty(value = "商户号", index = 3 )
    private String agencyName;
    @ExcelIgnore
    private Integer channelType;
    @ExcelProperty(value = "收款渠道", index = 4)
    private String channelTypeStr;
    @ColumnWidth(19)
    @ExcelProperty(value = "流水号", index = 5 )
    private String channelTradeSn;

    @ExcelProperty(value = "联系人", index = 6 )
    private String receiver;
    @ColumnWidth(15)
    @ExcelProperty(value = "联系方式", index = 7 )
    private String phone;
    @ColumnWidth(15)
    @ExcelProperty(value = "售后类型", index = 8 )
    private String salesTyprStr;
    @ExcelIgnore
    private Integer salesType;
    @ExcelProperty(value ="应退总金额(元)", index = 9)
    private BigDecimal shouldRefundSum;
    @ExcelProperty(value = "实退总金额(元)", index = 10 )
    private String salesPay;
    @ExcelProperty(value = "售后状态", index = 11 )
    private String salesStatusStr;
    @ExcelIgnore
    private Integer salesStatus;
    @ColumnWidth(15)
    @ExcelProperty(value = "售后原因", index = 12 )
    private String saleSelectionStr;

    @ExcelProperty(value = "售后备注",index = 13)
    private String addPostsaleRemark;

    @ExcelIgnore
    private Integer saleSelection;
    @ColumnWidth(15)
    @ExcelProperty(value = "创建时间", index = 14 )
    private Date createdAt;
    @ColumnWidth(15)
    @ExcelProperty(value = "退款时间", index = 15 )
    private Date refundAt;
    @ColumnWidth(15)
    @ExcelProperty(value = "退货时间", index = 16 )
    private Date returnedAt;

    @ExcelProperty(value = "退款方式", index = 17 )
    private String refundMethodStr;
    @ExcelIgnore
    private Integer refundMethod;
    @ColumnWidth(20)
    @ExcelProperty(value = "药品名称", index = 18 )
    private String skuName;
    @ExcelIgnore
    private Long wpId;
    @ExcelProperty(value = "退货数量", index = 19 )
    private BigDecimal returnQuantity;
    @ExcelProperty(value = "商品单价", index = 20 )
    private String salePrice;
    @ExcelProperty(value ="应退金额(元)", index = 21)
    private BigDecimal shouldRefund;
    @ExcelProperty(value = "实退金额(元)", index = 22 )
    private String returnPrice;

    @ExcelProperty(value = "收货备注",index = 23)
    private String receiptRemark;

    @ExcelProperty(value = "退款备注",index = 24)
    private String refundRemark;

}
