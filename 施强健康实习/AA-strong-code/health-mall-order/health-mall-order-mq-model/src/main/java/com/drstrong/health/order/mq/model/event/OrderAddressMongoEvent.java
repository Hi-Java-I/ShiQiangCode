package com.drstrong.health.order.mq.model.event;

import com.drstrong.health.common.mq.BaseMessage;
import com.drstrong.health.order.model.entity.OrderInfoMongoDO;
import com.drstrong.health.order.model.entity.WholeOrderInfoMongoDO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderAddressMongoEvent extends BaseMessage {

    private static final long serialVersionUID = -6699898018055165157L;

    @Deprecated
    private WholeOrderInfoMongoDO.OrderReceiverMongoDO orderReceiverMongoDO;

    private OrderInfoMongoDO.OrderReceiverMongoDO orderReceiverDO;

    @Override
    public String getSerialNumber() {
        return null;
    }
}
