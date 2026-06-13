package com.drstrong.health.order.model.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @ClassName: OperationOrderInfoVO
 * @Author:fant
 * @Description: 运营平台订单搜索列表子对象
 * @Date:Create in 20:52 2021/12/2
 * @version: v1.0
 */
@Data
@ApiModel("运营平台订单发票搜索列表子对象")
public class CmsOrderInvoiceBaseInfoVO implements Serializable {

    private static final long serialVersionUID = -7312835149049590031L;

    @ApiModelProperty("订单编号")
    private String orderSn;

    @ApiModelProperty("父订单编号")
    private String parentOrderSn;

    @ApiModelProperty("用户id")
    private Long userId;

    @ApiModelProperty("发票 id")
    private Long invoiceId;

    @ApiModelProperty("发票编号")
    private String invoiceSn;


    @ApiModelProperty("发票编号")
    private String nuonuoOrderSn;

    @ApiModelProperty("发票类型")
    private Integer invoiceType;

    @ApiModelProperty("sku 编码")
    private String skuCode;

    @ApiModelProperty("sku 名称")
    private String skuName;

    @ApiModelProperty("数量")
    private BigDecimal quantity;

    @ApiModelProperty("实付")
    private BigDecimal payTotalAmount;

    @ApiModelProperty("开票金额")
    private BigDecimal invoiceAmount;

    @ApiModelProperty("店铺ID")
    private Long storeId;

    @ApiModelProperty("店铺")
    private String storeName;

    @ApiModelProperty("供应商Id")
    private Long supplierId;

    @ApiModelProperty("供应商")
    private String supplierName;

    @ApiModelProperty("供应商编码")
    private String supplierCode;

    @ApiModelProperty("订单状态")
    private Integer orderStatus;

    @ApiModelProperty("订单类型")
    private Integer orderType;

    @ApiModelProperty("订单类型名称")
    private String orderTypeStr;

    @ApiModelProperty("发票状态")
    private Integer invoiceStatus;

    @ApiModelProperty("订单创建时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime orderCreateTime;

    @ApiModelProperty("开票申请时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime invoiceApplyTime;

}
