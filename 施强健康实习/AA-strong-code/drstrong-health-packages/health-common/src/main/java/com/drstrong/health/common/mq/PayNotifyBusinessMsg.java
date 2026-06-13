package com.drstrong.health.common.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * <p>
 *     支付回调业务消息
 * </p>
 *
 * @author xialiang
 * @since Created in 11:16 2021/12/15
 */
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PayNotifyBusinessMsg extends BaseMessage {

    private static final long serialVersionUID = 1L;

    /**
     * 支付人用户中心id
     */
    private Long payerUserId;
    /**
     * 总价值
     */
    private Integer totalFee;
    /**
     * 上游支付流水号
     */
    private String transactionId;
    /**
     * 订单编号
     */
    private String orderSn;
    /**
     * 订单类型
     */
    private Integer orderType;
    /**
     * 支付状态
     */
    private Integer payStatus;
    /**
     * 支付时间
     */
    private Long payTime;
    /**
     * 支付方式
     * 支付方式 1 微信
     */
    private Integer payWay;

    @Override
    public String getMessageId() {
        return this.getOrderSn();
    }
}
