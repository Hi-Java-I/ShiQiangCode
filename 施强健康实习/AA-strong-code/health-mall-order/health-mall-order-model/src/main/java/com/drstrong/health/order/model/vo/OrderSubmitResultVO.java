package com.drstrong.health.order.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName: OrderSubmitResultVO
 * @Author:fant
 * @Description: 订单提交结果vo对象
 * @Date:Create in 10:58 2021/12/20
 * @version: v1.0
 */
@Data
public class OrderSubmitResultVO implements Serializable {
    private static final long serialVersionUID = -1584213999297701574L;
    /**
     *应用编号
     */
    @ApiModelProperty(value = "应用编号", required = true)
    private String appId;
    /**
     *时间戳
     */
    @ApiModelProperty(value = "时间戳", required = true)
    private String timeStamp;
    /**
     *签名盐 随机数 使用时间戳
     */
    @ApiModelProperty(value = "签名盐 随机数 使用时间戳", required = true)
    private String nonceStr;
    /**
     *预支付id字段
     * 签名时字段名称使用package
     */
    @ApiModelProperty(value = "预支付id字段", required = true)
    private String packageStr;
    /**
     *签名方式
     */
    @ApiModelProperty(value = "签名方式", required = true)
    private String signType;
    /**
     *签名
     */
    @ApiModelProperty(value = "签名", required = true)
    private String paySign;

    /**
     *支付宝交易流水号
     */
    @ApiModelProperty(value = "交易流水号", required = true)
    private String tradeSn;

    @ApiModelProperty("医疗机构ID，仅在使用支付宝医保支付时才会返回")
    private String orgId;

    @ApiModelProperty("身份证号，仅在使用支付宝医保支付时才会返回")
    private String cardNo;

    @ApiModelProperty("院内卡类型，目前固定为02，仅在使用支付宝医保支付时才会返回")
    private String cardType;

    @ApiModelProperty("医疗机构订单号，仅在使用支付宝医保支付时才会返回")
    private String medOrgOrd;

    @ApiModelProperty("是否存在诊疗服务费")
    private Boolean consultFeeFlag;
}
