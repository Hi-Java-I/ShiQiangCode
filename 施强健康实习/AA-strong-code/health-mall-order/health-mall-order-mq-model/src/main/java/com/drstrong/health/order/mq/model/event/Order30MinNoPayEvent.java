package com.drstrong.health.order.mq.model.event;

import com.drstrong.health.common.mq.BaseMessage;
import com.drstrong.health.common.mq.support.IMqMessage;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * <p>
 *     订单30分钟未支付公众号推送提醒
 * </p>
 *
 * @author xialiang
 * @since Created in 11:45 2022/1/5
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Order30MinNoPayEvent extends BaseMessage {

    private static final long serialVersionUID = 6630140448576526823L;

    private String orderSn;

    @Override
    public String getSerialNumber() {
        return null;
    }
}
