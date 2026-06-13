package com.drstrong.health.cure.bo.old;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;


/**
 * @author xialiang
 * @Description 新支付服务 支付接口请求体
 * @date Created in 17:03 2021/12/7
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("支付接口请求体")
public class NewUnifiedOrderRequestBO {
    /**
     * 支付者用户中心id
     */
    @ApiModelProperty(value = "支付者用户中心id", required = true)
    @NotNull(message = "用户中心id不能为null")
    private Long ucUserId;
    /**
     *
     * 订单来源平台 0公众号 1小程序 2app 本期商城为小程序
     *
     * 本参数决定了支付时使用的appid
     */
    @ApiModelProperty(value = "订单来源平台 0公众号 1小程序 2app 本期商城为小程序", required = true)
    @Max(value = 2, message = "订单来源平台 0公众号 1小程序 2app")
    @Min(value = 0, message = "订单来源平台 0公众号 1小程序 2app")
    @NotNull(message = "订单来源平台不能为null")
    private Integer origin;
    /**
     * 订单类型 1处方药品 2问诊 3商城
     */
    @ApiModelProperty(value = "订单类型 1处方药品 2问诊 3商城", required = true)
    @Max(value = 3, message = "订单类型 1处方药品 2问诊 3商城")
    @Min(value = 1, message = "订单类型 1处方药品 2问诊 3商城")
    @NotNull(message = "订单类型 1处方药品 2问诊 3商城")
    private Integer orderType;
    /**
     * 订单编号
     */
    @ApiModelProperty(value = "订单编号", required = true)
    @NotNull(message = "订单编号不能为null")
    private String orderSn;
    /**
     * 订单id
     */
    @ApiModelProperty(value = "订单id", required = true)
    @NotNull(message = "订单id不能为null")
    private Long orderId;
    /**
     *商品描述 用于微信支付信息展示的商品名称，一般使用订单编号
     */
    @ApiModelProperty(value = "商品描述 用于微信支付信息展示的商品名称，一般使用订单编号", required = true)
    @NotNull(message = "商品描述不能为null")
    private String body;
    /**
     * 支付人openId
     */
    @ApiModelProperty(value = "支付人openId", required = true)
    @NotNull(message = "支付人openId不能为null")
    private String openId;
    /**
     * 支付金额，单位为分
     */
    @ApiModelProperty(value = "支付金额，单位为分", required = true)
    @NotNull(message = "支付金额不能为null")
    private Integer totalFee;
    /**
     * 支付人的ip，微信支付必填
     */
    @ApiModelProperty(value = "支付人的ip，微信支付必填", required = true)
    @NotNull(message = "支付人ip不能为null")
    private String ip;
    /**
     * 回调地址/topic/服务名 根据notifyType决定
     */
    @ApiModelProperty(value = "回调地址/topic/服务名 根据notifyType决定", required = true)
    @NotNull(message = "回调地址不能为null")
    private String notifyBusinessWay;
    /**
     * 回调类型 1 mq 2 http 3服务间feign调用
     */
    @ApiModelProperty(value = "回调类型 1 mq 2 http 3服务间feign调用", required = true)
    @Max(value = 1, message = "回调类型 1 mq 2 http 3服务间feign调用")
    @Min(value = 1, message = "回调类型 1 mq 2 http 3服务间feign调用")
    @NotNull(message = "回调类型不能为null")
    private Integer notifyType;
    /**
     * 商户号编号 1 海南商户号 2 桐庐商户号 3 商城商户号
     *
     * 本期只支持3商城商户号
     */
    @ApiModelProperty(value = "商户号编号 1 海南商户号 2 桐庐商户号 3 商城商户号", required = true)
    @NotNull(message = "商户号编号不能为null")
    private Integer mchId;

    public String getChannelSn(){
        return mchId + "-" + origin;
    }
}
