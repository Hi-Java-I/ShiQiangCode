package com.drstrong.health.order.mq.model.event;

import com.drstrong.health.common.mq.BaseMessage;
import com.drstrong.health.common.mq.support.IMqMessage;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @ClassName: OrderAutoCheckEvent
 * @Author:fant
 * @Description: 订单查询支付的event对象
 * @Date:Create in 11:18 2021/12/21
 * @version: v1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderQueryPayEvent extends BaseMessage {

    private static final long serialVersionUID = -6558328733249586791L;
    private String orderSn;

    @Override
    public String getSerialNumber() {
        return null;
    }
}
