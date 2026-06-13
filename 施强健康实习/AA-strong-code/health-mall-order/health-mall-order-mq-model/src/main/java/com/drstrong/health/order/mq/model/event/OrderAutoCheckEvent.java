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
 * @Description: 订单自动审核
 * @Date:Create in 11:18 2021/12/21
 * @version: v1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderAutoCheckEvent extends BaseMessage {

    private static final long serialVersionUID = -1910948397996013171L;
    private String orderSn;

    @Override
    public String getSerialNumber() {
        return null;
    }
}
