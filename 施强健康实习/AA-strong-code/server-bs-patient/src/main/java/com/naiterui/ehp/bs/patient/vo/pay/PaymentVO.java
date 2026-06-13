/**
 *
 */
package com.naiterui.ehp.bs.patient.vo.pay;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 预支付信息
 * @author lichaopi
 * @since 2.16.0
 */
@ApiModel(value = "PaymentVO", description = "预支付信息")
public class PaymentVO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -4163163225282632092L;

    /**
     * 公众号名称，由商户传入
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @ApiModelProperty(value = "公众号名称，由商户传入")
    private String appId;

    /**
     * 时间戳，自 1970 年以来的秒数
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @ApiModelProperty(value = "时间戳，自 1970 年以来的秒数")
    private String timeStamp;

    /**
     * 随机串
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @ApiModelProperty(value = "随机串")
    private String nonceStr;

    /**
     * package
     */
    @JsonProperty("package")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @ApiModelProperty(value = "package")
    private String packageStr;

    /**
     * 微信签名方式
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @ApiModelProperty(value = "微信签名方式")
    private String signType;

    /**
     * 微信签名
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @ApiModelProperty(value = "微信签名")
    private String paySign;

    /**
     * 订单号
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @ApiModelProperty(value = "订单号")
    private String orderSn;

    /**
     * 支付流水号
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @ApiModelProperty(value = "支付流水号")
    private String tradeSn;

    public String getAppId() {
        return appId;
    }

    public void setAppId(String appId) {
        this.appId = appId;
    }

    public String getTimeStamp() {
        return timeStamp;
    }

    public void setTimeStamp(String timeStamp) {
        this.timeStamp = timeStamp;
    }

    public String getNonceStr() {
        return nonceStr;
    }

    public void setNonceStr(String nonceStr) {
        this.nonceStr = nonceStr;
    }

    public String getPackageStr() {
        return packageStr;
    }

    public void setPackageStr(String packageStr) {
        this.packageStr = packageStr;
    }

    public String getSignType() {
        return signType;
    }

    public void setSignType(String signType) {
        this.signType = signType;
    }

    public String getPaySign() {
        return paySign;
    }

    public void setPaySign(String paySign) {
        this.paySign = paySign;
    }

    public String getOrderSn() {
        return orderSn;
    }

    public void setOrderSn(String orderSn) {
        this.orderSn = orderSn;
    }

    public String getTradeSn() {
        return tradeSn;
    }

    public void setTradeSn(String tradeSn) {
        this.tradeSn = tradeSn;
    }

}
