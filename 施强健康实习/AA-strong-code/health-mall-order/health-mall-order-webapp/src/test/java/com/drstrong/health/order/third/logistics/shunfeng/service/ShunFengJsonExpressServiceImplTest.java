package com.drstrong.health.order.third.logistics.shunfeng.service;

import com.drstrong.health.order.model.bo.LogisticsInfoBO;
import com.drstrong.health.order.service.logistics.ILogisticsTraceService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * @author Mars
 * @description
 * @createDate 2021/12/29 11:12
 */
@SpringBootTest
class ShunFengJsonExpressServiceImplTest {

    @Autowired
    private ILogisticsTraceService shunfeng;

    @Test
    void testGetTrace() {
        String deliveryId = "SF1345785003851";
        String phone = "9167";
        LogisticsInfoBO trace = shunfeng.getTrace(deliveryId, phone);
        System.out.println(trace);
    }

    @Test
    void testGetTrace2() {
        String deliveryId = "SF1350075835214";
        String phone = "6655";
        LogisticsInfoBO trace = shunfeng.getTrace(deliveryId, phone);
        System.out.println(trace);
    }

}