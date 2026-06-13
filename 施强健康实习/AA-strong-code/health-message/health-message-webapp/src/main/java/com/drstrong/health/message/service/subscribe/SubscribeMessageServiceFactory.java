package com.drstrong.health.message.service.subscribe;

import com.drstrong.health.common.utils.SpringContextHolder;
import com.drstrong.health.message.constants.MessageSubscribeConstant;
import com.drstrong.health.message.service.subscribe.Impl.*;


/**
 * 微信订阅消息推送类工厂
 *
 * @author gujiadi@cnstrong.cn
 * @since 2021/12/24
 */
public class SubscribeMessageServiceFactory {


    private SubscribeMessageServiceFactory() {
    }

    public static ISubscribeMessageService getMessage(String msgType) {
        ISubscribeMessageService messageSubscribe = null;
        switch (msgType) {
            case MessageSubscribeConstant.ILLNESS_CONSULTING:
            case MessageSubscribeConstant.DOCTOR_ACCEPT_CONSULT:
                messageSubscribe = SpringContextHolder.getBean(SendOutLine.class);
                break;
            case MessageSubscribeConstant.RECOM_EXPIRY_NOTICE:
            case MessageSubscribeConstant.RECOM_INFO:
                messageSubscribe = SpringContextHolder.getBean(SendRecomInfo.class);
                break;
            case MessageSubscribeConstant.ORDER_NO_BUY:
                messageSubscribe = SpringContextHolder.getBean(SendOrderNoBuy.class);
                break;
            case MessageSubscribeConstant.APPOINTMENT_CANCELLATION:
                messageSubscribe = SpringContextHolder.getBean(AppointmentCancellation.class);
                break;
            case MessageSubscribeConstant.NEW_RECOM_EXPIRY_NOTICE:
                messageSubscribe = SpringContextHolder.getBean(NewSendRecomInfo.class);
                break;
            default:
                break;
        }
        return messageSubscribe;

    }
}
