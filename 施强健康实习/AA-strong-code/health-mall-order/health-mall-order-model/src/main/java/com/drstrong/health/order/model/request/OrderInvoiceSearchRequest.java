package com.drstrong.health.order.model.request;

import com.drstrong.health.order.constants.enums.OrderTypeEnum;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @ClassName: OrderSearchRequest
 * @Author:fant
 * @Description: 运营后台订单搜索请求对象
 * @Date:Create in 20:41 2021/12/2
 * @version: v1.0
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel("运营后台订单发票搜索请求对象")
public class OrderInvoiceSearchRequest extends PageRequestVO implements Serializable {

    private static final long serialVersionUID = -5923973036967107542L;
    /**
     * {@link OrderTypeEnum}
     */
    @ApiModelProperty(value = "订单类型 1-西药 2-中药", hidden = true)
    private Integer orderType;

    @ApiModelProperty(value = "发票类型1-正票 2-红票")
    private Integer invoiceType;

    @ApiModelProperty("发票 id")
    private Long invoiceId;

    @ApiModelProperty("发票编号")
    private Long invoiceSn;

    @ApiModelProperty("订单号")
    private String orderSn;

    @ApiModelProperty(value = "用户 id", hidden = true)
    private Long userId;

    @ApiModelProperty("sku id")
    private Long skuId;

    @ApiModelProperty("sku 编码")
    private String skuCode;

    @ApiModelProperty("sku 名称")
    private String skuName;

    @ApiModelProperty("店铺Id")
    private Long storeId;

    @ApiModelProperty("供应商 id")
    private Long supplierId;

    @ApiModelProperty("发票状态")
    private Integer invoiceStatus;

    @ApiModelProperty("订单创建开始时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime orderCreateStartTime;

    @ApiModelProperty("订单创建结束时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime orderCreateEndTime;

    @ApiModelProperty("开票申请开始时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime invoiceApplyStartTime;

    @ApiModelProperty("开票申请结束时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime invoiceApplyEndTime;


    /**
     * 新增字符类型参数，CMS 查询使用
     */

    @ApiModelProperty("订单创建开始时间")
    private String orderCreateStartTimeStr;

    @ApiModelProperty("订单创建结束时间")
    private String orderCreateEndTimeStr;

    @ApiModelProperty("开票申请开始时间")
    private String invoiceApplyStartTimeStr;

    @ApiModelProperty("开票申请结束时间")
    private String invoiceApplyEndTimeStr;

}
