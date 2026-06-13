package com.drstrong.health.order.service;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.utils.JsonUtils;
import com.drstrong.health.order.SpringBootTests;
import com.drstrong.health.order.factory.OrderSupplierOperateFactory;
import com.drstrong.health.order.feign.IRecommendFeignClient;
import com.drstrong.health.order.model.bo.LogisticsInfoBO;
import com.drstrong.health.order.model.entity.OrderDO;
import com.drstrong.health.order.third.logistics.zto.service.ZtoExpressServiceImpl;
import com.drstrong.health.payment.mq.model.PayNotifyBusinessMsg;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomBO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;


/**
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2021/6/21 17:22.
 */
class OrderServiceTest extends SpringBootTests {

    @Resource
    private IOrderService orderService;
    @Resource
    private IDepositBusinessService depositBusinessService;

    @Resource
    private OrderSupplierOperateFactory orderSupplierOperateFactory;
    @Resource
    private ZtoExpressServiceImpl ztoExpressService;
    @Resource
    private IRecommendFeignClient recommendFeignClient;

    @Test
    void testPallCallBack(){
        String message = "{\"payerUserId\":6028572,\"totalFee\":1,\"transactionId\":\"11111111111\",\"orderSn\":\"2112311116000498572\",\"orderType\":3,\"payStatus\":0,\"payTime\":1640934009943,\"payWay\":1}";

        PayNotifyBusinessMsg payNotifyBusinessMsg = JSON.parseObject(message, PayNotifyBusinessMsg.class);
        orderService.payCallBack(payNotifyBusinessMsg);

    }

    @Test
    void testMysql(){
        List<OrderDO> orderDOS = orderService.selectByStoreId(42L);
        orderDOS.forEach(System.out::println);
    }
    @Test
    void testCheckService(){
        depositBusinessService.systemAutoConfirmChinese();
    }


    @Test
    @DisplayName("测试样例")
    void test1() {
        System.out.println("test for health-mall-order");
    }

    @Test
    void testSendDeposit(){

    }

    @Test
    void getTrace(){
        List<MedicationRecomBO> recomList = recommendFeignClient.getRecomList("19914");
        System.out.println(JsonUtils.toJSONString(recomList));
    }
}
