package com.drstrong.health.order.third.invoice.nuonuo.req;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class SaveScanTempReq implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 订单号（必填）
     */
    private String orderNo;

    /**
     * 销售方税号（必填）
     */
    private String salerTaxNum;

    /**
     * 销售方地址（非必填）
     */
    private String salerAddress;

    /**
     * 销售方电话（非必填）
     */
    private String salerTel;

    /**
     * 销售方银行账号（非必填）
     */
    private String salerAccount;

    /**
     * 开票员ID(诺诺网对应开票员ID)（非必填）
     */
    private String clerkId;

    /**
     * 部门ID(诺诺网对应部门ID)（非必填）
     */
    private String departmentId;

    /**
     * 开票人名称（必填）
     */
    private String clerk;

    /**
     * 收款人名称（非必填）
     */
    private String payee;

    /**
     * 复核人名称（非必填）
     */
    private String checker;

    /**
     * 单据时间(不填写根据提交时间生成、格式: yyyy-MM-dd HH:mm:ss)（非必填）
     */
    private String invoiceDate;

    /**
     * 订单金额 (含税，精确到小数点后两位)（非必填）
     */
    private String orderTotal;

    /**
     * 备注信息 (发票票面备注栏)（必填）
     */
    private String remark;

    /**
     * 购方名称（非必填）
     */
    private String buyerName;

    /**
     * 购方税号（非必填）
     */
    private String buyerTaxNum;

    /**
     * 购方银行账户（非必填）
     */
    private String buyerAccount;

    /**
     * 通知交付邮箱（非必填）
     */
    private String notifyEmail;

    /**
     * 购方电话（非必填）
     */
    private String buyerTel;

    /**
     * 购方手机（开票成功会短信提醒购方，不受推送方式影响）
     */
    private String buyerPhone;

    /**
     * 购方地址（非必填）
     */
    private String buyerAddress;

    /**
     * 通知交付手机号码（非必填）
     */
    private String notifyPhone;

    /**
     * 购方抬头是否可编辑: (0:可编辑、1:不可编辑)，默认 0（非必填）
     */
    private String buyerInfoEditAble;

    /**
     * 成品油标志(0:非成品油, 1:成品油)，默认 0（非必填）
     */
    private String productOilFlag;

    /**
     * 清单标志(0:根据项目明细数量,自动产生清单、1:将项目明细信息打印至清单.注意:电票或成品油发票只支持0)，默认 0（必填）
     */
    private String listFlag;

    /**
     * 清单项目名称（非必填）
     */
    private String listName;

    /**
     * 发票开具回调地址（非必填）
     */
    private String callBackUrl;

    /**
     * 发票种类(只能传 p:普通发票(电子)、 c:普通发票(纸质)、 b:专用发票(电子)、 s:专用发票(纸质)、 e:收购发票(电子)、 f:收购发票(纸质)、 r:普通发票(卷式)中的 一种)（非必填）
     */
    private String invoiceLine;

    /**
     * 开票类型:1,正票;2,红票
     */
    private String invoiceType;

    /**
     * 冲红时填写的对应蓝票发票代码（红票必填，不满12位请左补0）
     */
    private String invoiceCode;


    /**
     * 冲红时填写的对应蓝票发票号码（红票必填，不满8位请左补0）
     */
    private String invoiceNum;

    /**
     * 商品明细信息（必填）
     */
    private List<InvoiceDetail> detail;

    private List<InvoiceDetail> invoiceDetail;

}
