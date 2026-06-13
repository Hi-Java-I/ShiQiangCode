package com.drstrong.health.order.third.logistics.ems.service;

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
class EmsExpressServiceImplTest {

    @Autowired
    private ILogisticsTraceService chineseMedicineYouzheng;

    @Test
    void testGetTrace() {
        String deliveryId = "1242211543499";
        LogisticsInfoBO trace = chineseMedicineYouzheng.getTrace(deliveryId, null);
        System.out.println(trace);
    }

}