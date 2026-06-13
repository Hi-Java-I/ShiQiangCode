package com.drstrong.health.message.constants;

/**
 * 订阅消息常量类
 *
 * @author gujiadi@cnstrong.cn
 * @since 2021/12/24
 */
public interface MessageSubscribeConstant {

    /**
     * 病情咨询
     */
    String ILLNESS_CONSULTING = "ILLNESS_CONSULTING";

    /**
     * 处方未购提醒
     */
    String RECOM_EXPIRY_NOTICE = "RECOM_EXPIRY_NOTICE";

    /**
     * 订单未购提醒
     */
    String ORDER_NO_BUY = "ORDER_NO_BUY";

    /**
     * 处方
     */
    String RECOM_INFO = "RECOM_INFO";

    /**
     * 医生接诊
     */
    String DOCTOR_ACCEPT_CONSULT = "DOCTOR_ACCEPT_CONSULT";

    /**
     * 取消预约
     */
    String APPOINTMENT_CANCELLATION = "APPOINTMENT_CANCELLATION";

    /**
     * 处方未购提醒+处方新
     */
    String NEW_RECOM_EXPIRY_NOTICE = "NEW_RECOM_EXPIRY_NOTICE";
}
