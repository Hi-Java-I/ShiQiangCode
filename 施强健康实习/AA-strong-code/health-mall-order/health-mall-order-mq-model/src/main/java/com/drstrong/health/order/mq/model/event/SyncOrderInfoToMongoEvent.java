package com.drstrong.health.order.mq.model.event;


import com.drstrong.health.order.model.entity.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.context.ApplicationEvent;

import java.io.Serializable;
import java.util.List;

public class SyncOrderInfoToMongoEvent extends ApplicationEvent implements Serializable {

    private static final long serialVersionUID = -1L;

    public SyncOrderInfoToMongoEvent(Object source) {
        super(source);
    }

    @AllArgsConstructor
    @Data
    @Builder
    @NoArgsConstructor
    public static class OrderMongoInfo implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * 子订单
         */
        private OrderDO orderDO;

        /**
         * 子订单明细
         */
        private List<OrderItemDO> orderItemDOList;

        /**
         * 子订单处方明细
         */
        private List<OrderItemPrescriptionDO> orderItemPrescriptionDOList;

        /**
         * 订单收货信息
         */
        private OrderReceiverDO orderReceiverDO;

        /**
         * 订单发票
         */
        private OrderInvoiceDO orderInvoiceDO;

        /**
         * 订单物流
         */
        private LogisticsOrderDO logisticsOrderDO;

        /**
         * 订单商品政策信息
         */
        private List<OmsOrderSkuIncentivePolicyDO> orderSkuIncentivePolicyDOList;
    }

}
