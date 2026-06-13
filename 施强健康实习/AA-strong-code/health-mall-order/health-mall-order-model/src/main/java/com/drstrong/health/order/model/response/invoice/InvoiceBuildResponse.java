package com.drstrong.health.order.model.response.invoice;

import com.drstrong.health.order.model.request.invoice.InvoiceBuildRequest;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @ClassName: InvoiceBuildResponse
 * @Author:fant
 * @Description: 申请开票返回对象
 * @Date:Create in 21:31 2023/9/6
 * @version: 发票改每刻1.0
 */
@Data
@NoArgsConstructor
@ApiModel(value = "InvoiceBuildResponse", description = "申请开票返回对象")
public class InvoiceBuildResponse extends InvoiceBuildRequest implements Serializable {
    private static final long serialVersionUID = -8463933857934574073L;

   /* *//**
     * 订单id
     *//*
    @ApiModelProperty(value = "订单id", hidden = true)
    private Long orderId;

    *//**
     * 下单用户ID
     *//*
    @ApiModelProperty(value = "下单用户ID", hidden = true)
    private Long userId;

    *//**
     * 下单用户姓名
     *//*
    @ApiModelProperty(value = "下单用户姓名", hidden = true)
    private String userName;

    *//**
     * 购买者姓名
     *//*
    @ApiModelProperty(value = "购买者姓名", hidden = true)
    private String buyerName;

    *//**
     * 下单用户手机号
     *//*
    @ApiModelProperty(value = "下单用户手机号", hidden = true)
    private String userPhone;

    *//**
     * 发票类型(1:正票,2:红票)
     *//*
    @ApiModelProperty(value = "发票类型(1:正票,2:红票)", hidden = true)
    private Integer invoiceType;

    *//**
     * 开票状态(1:待开票,2:开票中,3:开票成功,4开票失败)
     *//*
    @ApiModelProperty(value = "开票状态(1:待开票,2:开票中,3:开票成功,4开票失败)", hidden = true)
    private Integer invoiceStatus;


    *//**
     * 购方电话
     *//*
    @ApiModelProperty(value = "购方电话", hidden = true)
    private String buyerTel;

    *//**
     * 购方地址
     *//*
    @ApiModelProperty(value = "购方地址", hidden = true)
    private String buyerAddress;

    *//**
     * 第三方开票提交申请结果描述
     *//*
    @ApiModelProperty(value = "第三方开票提交申请结果描述", hidden = true)
    private String applyResultMsg;

    *//**
     * 查询第三方开票结果描述
     *//*
    @ApiModelProperty(value = "查询第三方开票结果描述", hidden = true)
    private String resultMsg;

    *//**
     * 诺诺扫码开票url地址
     *//*
    @ApiModelProperty(value = "诺诺扫码开票url地址", hidden = true)
    private String applyUrl;

    *//**
     * 查看诺诺发票url地址
     *//*
    @ApiModelProperty(value = "查看诺诺发票url地址", hidden = true)
    private String resultUrl;

    *//**
     * 开正票时第三方返回的发票代码
     *//*
    @ApiModelProperty(value = "开正票时第三方返回的发票代码", hidden = true)
    private String invoiceCode;

    *//**
     * 开票时第三方返回的发票号码
     *//*
    @ApiModelProperty(value = "开票时第三方返回的发票号码", hidden = true)
    private String invoiceNum;

    *//**
     * 开票时第三方返回的发票流水号,发票流水号是唯一的
     *//*
    @ApiModelProperty(value = "开票时第三方返回的发票流水号,发票流水号是唯一的", hidden = true)
    private String invoiceSerialNum;

    *//**
     * 开票时第三方返回的发票pdf地址
     *//*
    @ApiModelProperty(value = "开票时第三方返回的发票pdf地址", hidden = true)
    private String invoiceFileUrl;

    *//**
     * 失效状态
     *//*
    @ApiModelProperty(value = "失效状态", hidden = true)
    private Integer expireStatus;


    *//**
     * 开票时间
     *//*
    @ApiModelProperty(value = "开票时间", hidden = true)
    private Date issueTime;*/

}
