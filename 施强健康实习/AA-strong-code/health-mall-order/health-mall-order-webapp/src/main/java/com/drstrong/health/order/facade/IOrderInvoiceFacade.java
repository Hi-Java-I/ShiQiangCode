package com.drstrong.health.order.facade;

/**
 * 订单发票 facade
 *
 * @author liuqiuyi
 * @date 2022/8/25 20:02
 */
public interface IOrderInvoiceFacade {
    /**
     * 订单发票开红票
     *
     * @author liuqiuyi
     * @date 2022/8/25 20:05
     */
    void orderInvoiceRefund(String param);


    /**
     * 发票开具失败告警
     *
     * @param param
     * @author zhangzhenwu
     */
    void orderInvoiceFailAlarm(String param);

    /**
     * 定时任务扫描缓存执行回调
     */
    void maycurInvoiceCallback(String param);
}
