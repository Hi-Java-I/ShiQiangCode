package com.drstrong.health.order.mq.model.event;

import com.drstrong.health.common.mq.BaseMessage;
import com.drstrong.health.order.model.entity.OrderInfoMongoDO;
import com.drstrong.health.order.model.entity.WholeOrderInfoMongoDO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * @description: 物流信息同步至mongo的事件
 * @author: Mars
 * @date: 2022/1/6 14:10
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LogisticsOrderMongoEvent extends BaseMessage {

    private static final long serialVersionUID = 5980359545131545115L;

    @Deprecated
    private WholeOrderInfoMongoDO.LogisticsOrderMongoDO logisticsOrderMongoDO;

    private OrderInfoMongoDO.LogisticsOrderMongoDO logisticsOrderDO;

    @Override
    public String getSerialNumber() {
        return null;
    }

}
