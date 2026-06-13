package com.drstrong.health.order.service;

import com.drstrong.health.order.OrderSpringBootApplication;
import com.drstrong.health.order.model.request.CombineMyOrderRequest;
import com.drstrong.health.order.remote.outer.plus.PayRemotePlusService;
import com.drstrong.health.payment.model.response.inner.PayQueryResultBO;
import com.drstrong.health.payment.mq.model.PayNotifyBusinessMsg;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.BeanUtils;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/8/9 9:37
 */

@RunWith(SpringRunner.class)
@SpringBootTest(classes = OrderSpringBootApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class OrderCombineServiceImplTest {

    @Resource
    private IOrderCombineService orderCombineService;

    @Resource
    private PayRemotePlusService payRemotePlusService;

    @Test
    public void testSelectPage() {
        // Arrange
        CombineMyOrderRequest request = new CombineMyOrderRequest();
        request.setOrderStatus(1);
        request.setOrderType(4);
        request.setPageNo(1);
        request.setPageSize(2);
//        request.setUserId(1232131L);


//        orderCombineService.selectPage(request);
    }


    @Test
    public void payQuery(){
        PayQueryResultBO payQueryResultBO = payRemotePlusService.payQuery("0922082420033927171");
        PayNotifyBusinessMsg payNotifyBusinessMsg = new PayNotifyBusinessMsg();
        BeanUtils.copyProperties(payQueryResultBO, payNotifyBusinessMsg);

        orderCombineService.combinePayCallBack(payNotifyBusinessMsg);
    }

}
