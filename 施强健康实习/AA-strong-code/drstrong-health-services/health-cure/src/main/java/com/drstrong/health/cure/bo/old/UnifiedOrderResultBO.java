package com.drstrong.health.cure.bo.old;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
@Data
@Builder
public class UnifiedOrderResultBO implements Serializable {

    private static final long serialVersionUID = -6541558399904328352L;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String codeUrl;

    /**
     * 公众号名称，由商户传入
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String appId;

    /**
     * 时间戳，自 1970 年以来的秒数
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String timeStamp;

    /**
     * 随机串
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String nonceStr;

    /**
     * package
     */
    @JsonProperty("package")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String packageStr;

    /**
     * 微信签名方式
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String signType;

    /**
     * 微信签名
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String paySign;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String prepayId;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String partnerId;

    /**
     * 订单号
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String orderSn;

    /**
     * 订单支付状态
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Integer payStatus;

    /**
     * 支付流水号
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String tradeSn;

}
