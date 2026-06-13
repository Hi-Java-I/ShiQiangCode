package com.drstrong.health.cure.bo.old;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author xialiang
 * @Description 新支付服务
 * @date Created in 10:04 2021/12/9
 */
@Data
@Builder
@ApiModel("退款接口请求体")
@AllArgsConstructor
@NoArgsConstructor
public class NewRefundRequestBO {
    /**
     * 订单编号
     */
    @ApiModelProperty(value = "订单编号", required = true)
    private String orderSn;
    /**
     *售后单号
     */
    @ApiModelProperty(value = "售后单号", required = true)
    private Long postSaleOrderId;
    /**
     *售后单号
     */
    @ApiModelProperty(value = "售后单号", required = true)
    private String postSaleSn;
    /**
     * 总金额
     */
    private Integer totalFee;
    /**
     *退款金额
     */
    @ApiModelProperty(value = "退款金额", required = true)
    private Integer refundFee;
    /**
     *业务回调地址/业务回调topic/业务回调服务名称
     */
    @ApiModelProperty(value = "业务回调地址/业务回调topic/业务回调服务名称", required = true)
    private String notifyBusinessWay;
    /**
     *回调类型 1 mq 2 http 3服务间feign调用
     */
    @ApiModelProperty(value = "回调类型 1 mq 2 http 3服务间feign调用", required = true)
    private Integer notifyType;
}
