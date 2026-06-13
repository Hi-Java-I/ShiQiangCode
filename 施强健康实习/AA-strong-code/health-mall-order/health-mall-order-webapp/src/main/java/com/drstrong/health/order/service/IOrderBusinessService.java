package com.drstrong.health.order.service;

import com.drstrong.health.order.model.response.order.ManualReceiveOrderResponse;

import java.util.List;

/**
 * @description: 订单业务类
 * @author: Mars
 * @date: 2021/12/26 11:54
 */
public interface IOrderBusinessService {

    /**
     * 更新物流信息，当物流签收时，更新订单状态为“已签收”（定时任务调用）
     */
    void refreshLogisticsAndReceivedOrder();

    /**
     * 将推送三方药店失败的订单重新修改为推送中，然后交由由RocketMQ消费者处理（定时任务调用）
     */
//    void pushFailToPushingOrder();

    /**
     * 发货后超过15天未完成时，系统自动完成（定时任务调用）
     */
    void receivedOverdueOrder();

    /**
     * 手动后门接口：完成某一个订单
     * @param orderSn
     */
    void receivedOneOrder(String orderSn);

    /**
     * 系统自动轮询天江处方查询确认中药订单状态（定时任务调用）
     */
    void systemAutoConfirmChinese();

    /**
     * 手动签收订单
     *
     * @param orderSn 订单编号
     * @author liuqiuyi
     * @date 2023/11/14 13:44
     */
    ManualReceiveOrderResponse manualReceiveOrder(String orderSn, Long operateUserId);

    /**
     * 处理用药周期签收逻辑
     * 默认已签收去处理
     *
     * @param orderSnList
     */
    void handleSignedOnlineMedicationCyclePlanBatch(List<String> orderSnList);

    /**
     * 订单状态校验,用于及时发现订单流转过程中,因为业务异常导致订单状态卡主,不能及时流转的问题
     *
     * @author liuqiuyi
     * @date 2025/5/25 21:27
     */
    void orderStatusExceptionCheck();
}
