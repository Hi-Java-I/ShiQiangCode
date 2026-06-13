package com.drstrong.health.order.mq.model.event;


import com.drstrong.health.order.model.dto.SubOrdersAndItemsCombineDTO;
import com.drstrong.health.order.model.entity.OrderDO;
import com.drstrong.health.order.model.entity.OrderPrescriptionDO;
import com.drstrong.health.order.model.entity.OrderReceiverDO;
import com.drstrong.health.order.model.entity.WholeOrderInfoMongoDO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.context.ApplicationEvent;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName: OrderInfoToMongoEvent
 * @Author:fant
 * @Description: 订单同步至mongo的事件
 * @Date:Create in 15:40 2021/12/19
 * @version: V1.0
 */
public class OrderInfoToMongoEvent extends ApplicationEvent implements Serializable {
    private static final long serialVersionUID = 7527961677382677163L;

    public OrderInfoToMongoEvent(Object source) {
        super(source);
    }

    @AllArgsConstructor
    @Data
    @NoArgsConstructor
    public static class OrderMongoCombineInfo implements Serializable {
        private static final long serialVersionUID = 5685937300630375521L;
        /**
         * 子订单
         */
        private OrderDO orderDO;
        /**
         * 子订单组合信息
         */
        private SubOrdersAndItemsCombineDTO subOrdersAndItemsCombineDTO;
        /**
         * 收货人对象
         */
        private OrderReceiverDO orderReceiverDO;

        /**
         * 订单关联的处方列表
         */
        private List<OrderPrescriptionDO> orderPrescriptionDOList;

        /**
         * 订单开发票记录表
         */
        private WholeOrderInfoMongoDO.OrderInvoiceMongoDO invoiceMongoDO;

        /**
         * 物流信息
         */
        private WholeOrderInfoMongoDO.LogisticsOrderMongoDO logisticsOrderMongoDO;
    }

}
