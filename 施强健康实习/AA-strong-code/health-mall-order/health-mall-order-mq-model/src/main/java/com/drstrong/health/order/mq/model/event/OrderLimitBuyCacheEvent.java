package com.drstrong.health.order.mq.model.event;

import com.drstrong.health.common.mq.BaseMessage;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName: OrderAutoCheckEvent
 * @Author:fant
 * @Description: 订单限购
 * @Date:Create in 11:18 2021/12/21
 * @version: v1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderLimitBuyCacheEvent extends BaseMessage {

    private static final long serialVersionUID = 2806635269387672339L;
    private String orderSn;
    private Long  ucPatientId;


    @Override
    public String getSerialNumber() {
        return null;
    }
}
