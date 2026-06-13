package com.drstrong.health.common.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class JdLogisticsMqMsg extends BaseMessage {

    /**
     * 京东物流快递单号
     */
    private String deliveryId;

    /**
     * 订单编号
     */
    private String orderSn;

    @Override
    public String getSerialNumber() {
        return String.valueOf(this.orderSn);
    }
}
