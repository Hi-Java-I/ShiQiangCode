package com.drstrong.health.order.mq.model.event;

import com.drstrong.health.common.mq.BaseMessage;
import com.drstrong.health.common.mq.support.IMqMessage;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName: ThirdStoreOrderEvent
 * @Author:fant
 * @Description: 三方订单事件对象
 * @Date:Create in 15:37 2021/12/22
 * @version: v1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ThirdStoreOrderEvent extends BaseMessage {
    private static final long serialVersionUID = -2897416698489922940L;
    /**
     * 订单编号
     */
    private String parentOrderSn;

    /**
     * 子订单编号(不包含已经取消的订单)
     */
    private List<String> orderSns;

    @Override
    public String getSerialNumber() {
        return null;
    }
}
