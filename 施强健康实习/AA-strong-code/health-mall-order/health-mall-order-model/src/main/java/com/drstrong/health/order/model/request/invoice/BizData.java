package com.drstrong.health.order.model.request.invoice;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
public class BizData implements Serializable {


    private static final long serialVersionUID = -3612698122569513439L;

    /**
     * 在线开票类型
     */
    public static final String ONLINE = "ONLINE";

    /**
     * 业务编码
     */
    @ApiModelProperty("业务编码")
    private String bizCode;

    /**
     * 发票代码
     */
    @ApiModelProperty("发票代码")
    private String invoiceBizCode;

    /**
     * 发票号码
     */
    @ApiModelProperty("发票号码")
    private String invoiceNumber;

    /**
     * 发票类型
     */
    @ApiModelProperty("发票类型")
    private String invoiceType;

    /**
     * 发票类型描述，
     * 增值税普通发票、增值税电子发票、增值税专用发票、增值税电子专用发票
     */
    @ApiModelProperty("发票类型描述")
    private String invoiceTypeDesc;

    /**
     * pdf文件下载地址
     */
    @ApiModelProperty("pdf文件下载地址")
    private String pdfUrl;

    /**
     * ofd文件下载地址
     */
    @ApiModelProperty("ofd文件下载地址")
    private String ofdUrl;

    /**
     * 开票日期
     */
    @ApiModelProperty("开票日期")
    private Long issueDate;

    /**
     * 校验码
     */
    @ApiModelProperty("校验码")
    private String checkCode;

    /**
     * 购方地址电话
     */
    @ApiModelProperty("购方地址电话")
    private String buyerAddressPhone;

    /**
     * 购方银行账号
     */
    @ApiModelProperty("购方银行账号")
    private String buyerBankAccount;

    /**
     * 购方抬头
     */
    @ApiModelProperty("购方抬头")
    private String buyerName;

    /**
     * 购方税号
     */
    @ApiModelProperty("购方税号")
    private String buyerTaxNumber;

    /**
     * 销方地址电话
     */
    @ApiModelProperty("销方地址电话")
    private String sellerAddressPhone;

    /**
     * 销方银行账号
     */
    @ApiModelProperty("销方银行账号")
    private String sellerBankAccount;

    /**
     * 销方抬头
     */
    @ApiModelProperty("销方抬头")
    private String sellerName;

    /**
     * 销方税号
     */
    @ApiModelProperty("销方税号")
    private String sellerTaxNumber;

    /**
     * 不含税总金额
     */
    @ApiModelProperty("不含税总金额")
    private BigDecimal totalPriceAmount;

    /**
     * 价税合计
     */
    @ApiModelProperty("价税合计")
    private BigDecimal totalPriceAndTax;

    /**
     * 总税额
     */
    @ApiModelProperty("总税额")
    private BigDecimal totalTaxAmount;

    /**
     * 开票人
     */
    @ApiModelProperty("开票人")
    private String issuerName;

    /**
     * 收款人
     */
    @ApiModelProperty("收款人")
    private String payeeName;

    /**
     * 复核人
     */
    @ApiModelProperty("复核人")
    private String validatorName;

    /**
     * 发票备注
     */
    @ApiModelProperty("发票备注")
    private String comment;

    /**
     * 是否红票
     */
    @ApiModelProperty("是否红票")
    private Boolean isRed;

    /**
     * 原发票代码
     */
    @ApiModelProperty("原发票代码")
    private String originalInvoiceBizCode;

    /**
     * 原发票号码
     */
    @ApiModelProperty("原发票号码")
    private String originalInvoiceNumber;

    /**
     * 红字信息表编号
     */
    @ApiModelProperty("红字信息表编号")
    private String noticeCode;

    /**
     * 开票类型
     */
    @ApiModelProperty("开票类型")
    private String importedVia;

    /**
     * 开票类型描述，
     * SMART_ID("智能识票"),
     * MANUAL("手动录入"),
     * ONLINE("在线开票"),
     * MANUAL_FILLING("手动填开"),
     * INTERFACE("接口开票"),
     * OTHER("其他");
     */
    @ApiModelProperty("开票类型描述")
    private String importedViaDesc;

    /**
     * 发票明细
     */
    @ApiModelProperty("发票明细")
    private List<DetailItems> detailItems;

    /**
     * 相关单据
     */
    @ApiModelProperty("相关单据")
    private List<DocumentCorrelates> documentCorrelates;

    /**
     * 提交日期
     */
    @ApiModelProperty("提交日期")
    private Long createdAt;

    /**
     * 提交人工号
     */
    @ApiModelProperty("提交人工号")
    private String createdEmployeeId;

    /**
     * 税控设备编码
     */
    @ApiModelProperty("税控设备编码")
    private String equipmentCode;

    /**
     * 发票类型代码，
     * 税控盘、税务 key、税控服务器
     * 007 纸质普票
     * 004 纸质专票
     * 金税盘
     * 2 纸质普票
     * 0 纸质专票
     */
    @ApiModelProperty("发票类型代码")
    private String invoiceTypeCode;
}
