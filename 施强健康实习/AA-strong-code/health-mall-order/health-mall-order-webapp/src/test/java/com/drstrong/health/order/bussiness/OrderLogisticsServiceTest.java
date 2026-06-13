package com.drstrong.health.order.bussiness;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.utils.DateUtils;
import com.drstrong.health.order.model.entity.LogisticsOrderDO;
import com.drstrong.health.order.mq.model.event.LogisticsOrderMongoEvent;
import com.drstrong.health.order.mq.OrderLogisticsHandler;
import com.drstrong.health.order.mq.consumer.OrderLogisticsConsumer;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * @author Mars
 * @description
 * @createDate 2021/12/30 19:41
 */
@Slf4j
@SpringBootTest
class OrderLogisticsServiceTest {

    @Autowired
    private OrderLogisticsConsumer orderLogisticsConsumer;

    @Autowired
    private OrderLogisticsHandler orderLogisticsHandler;

    @Test
    void testConsumerOrderLogistics() {
        String s = "{\"logisticsOrderMongoDO\":{\"orderSn\":\"2201081139020078572\",\"logisticsCompanyId\":3,\"logisticsCompanyName\":\"顺丰速运\",\"deliveryId\":\"SF1345785003851\",\"routeStatus\":0,\"logisticsType\":0,\"logisticsStatus\":0,\"remark\":\"\",\"createdAt\":\"1641640222503\",\"createdBy\":\"振康药店\",\"changedAt\":\"1641640222503\",\"changedBy\":\"振康药店\",\"delFlag\":0},\"serialNumber\":null}";
        LogisticsOrderMongoEvent logisticsOrderMongoEvent = JSON.parseObject(s, LogisticsOrderMongoEvent.class);
        System.out.println(logisticsOrderMongoEvent);
        orderLogisticsConsumer.onMessage(logisticsOrderMongoEvent);
    }

    @Test
    void testSendOrderLogistics() {
        LogisticsOrderDO logisticsOrderDO = new LogisticsOrderDO()
                .setId(2L)
                .setOrderId(554L)
                .setOrderSn("2201081139020078572")
                .setLogisticsCompanyId(3L)
                .setDeliveryId("SF1345785003851")
                .setRouteStatus(0)
                .setLogisticsType(0)
                .setLogisticsStatus(0)
                .setRemark(StringUtils.EMPTY)
                .setCreatedAt(DateUtils.strToDate("2022-01-08 16:04:34"))
                .setCreatedBy("振康药店")
                .setChangedBy("振康药店")
                .setChangedAt(DateUtils.strToDate("2022-01-08 16:29:46"))
                .setDelFlag(0);
        orderLogisticsHandler.sendOrderLogistics(logisticsOrderDO);

    }

}