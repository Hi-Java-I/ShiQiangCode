package com.drstrong.health.order.mq.model.event;

import com.drstrong.health.common.mq.BaseMessage;
import com.drstrong.health.order.constants.enums.InvoiceStatusEnum;
import com.drstrong.health.order.model.entity.OrderInfoMongoDO;
import com.drstrong.health.order.model.entity.OrderInvoiceDO;
import com.drstrong.health.order.model.entity.WholeOrderInfoMongoDO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.BeanUtils;

/**
 * @description: 发票信息同步至mongo的事件
 * @author: Mars
 * @date: 2022/1/6 14:10
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderInvoiceMongoEvent extends BaseMessage {

    private static final long serialVersionUID = 8340805886320959860L;

    @Deprecated
    private WholeOrderInfoMongoDO.OrderInvoiceMongoDO orderInvoiceMongoDO;

    private OrderInfoMongoDO.OrderInvoiceMongoDO orderInvoiceDO;

    @Override
    public String getSerialNumber() {
        return null;
    }
}
