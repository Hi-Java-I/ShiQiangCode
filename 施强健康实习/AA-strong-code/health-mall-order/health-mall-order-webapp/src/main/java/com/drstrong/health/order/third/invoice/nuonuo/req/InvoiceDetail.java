package com.drstrong.health.order.third.invoice.nuonuo.req;

import lombok.Data;

import java.io.Serializable;

@Data
public class InvoiceDetail implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 商品名称（必填）
     */
    private String goodsName;

    /**
     * 规格型号（非必填）
     */
    private String specType;

    /**
     * 单位（非必填）
     */
    private String unit;

    /**
     * 含税标志 (0:不含税 1:含税)（必填）
     */
    private String withTaxFlag;

    /**
     * 数量（单价、数量必须都填写或都不填）（非必填）
     */
    private String num;

    /**
     * 单价（单价、数量必须都填写或都不填）（非必填）
     */
    private String price;

    /**
     * 商品编码（如不传入，则自动匹配， 需签订免责协议）（必填）
     */
    private String goodsCode;

    /**
     * 优惠政策标志(0:不使用、1:使用)（非必填）
     */
    private String favouredPolicyFlag;

    /**
     * 优惠政策名称(favouredPolicyFlag为1时必填)（非必填）
     */
    private String favouredPolicyName;

    /**
     * 零税率标志(空:非零税率、1:免税、2:不征税、3:普通零税率)（非必填）
     */
    private String zeroRateFlag;

    /**
     * 税率（只支持 0.xx）（必填）
     */
    private String taxRate;

    /**
     * 折扣额(大于0表示该行有折扣，精确到小数点后两位)（非必填）
     */
    private String zke;

    /**
     * 扣除额(若大于0表示开具差额票，仅支持一条明细；精确到小数点后两位)（非必填）
     */
    private String deduction;

    /**
     * 含税金额（精确到小数点后两位，单价、数量 与 含税金额不能同时不填）（非必填）
     */
    private String taxIncludedAmount;

    /**
     * 商品的 skuCode
     */
    private String skuCode;

}
