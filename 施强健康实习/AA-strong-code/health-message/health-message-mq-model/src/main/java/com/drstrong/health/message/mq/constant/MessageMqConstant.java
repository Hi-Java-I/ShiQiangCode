package com.drstrong.health.message.mq.constant;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2021/12/24
 */
public class MessageMqConstant {
    private MessageMqConstant() {

    }

    public static final String MESSAGE_SUBSCRIBE_TOPIC = "top_message_subscribe";

    public static final String MESSAGE_SUBSCRIBE_TOPIC_TAG = "tag_message_subscribe";

    public static final String MESSAGE_SMS_TOPIC = "top_message_sms";

    public static final String MESSAGE_SMS_TOPIC_TAG = "tag_message_sms";

    /**
     * 订单推送失败报警 - tag
     */
    public static final String TAGID_MESSAGE_OREDRSEND_ALARM = "tagId_message_order_send_alarm";
    /**
     * 订单推送失败报警 - 消费者
     */
    public static final String GID_OREDRSEND_CONSUMER = "gId_message_order_send_alarm";
    /**
     * 系统报警 - topic
     */
    public static final String TOPID_MESSAGE_SYSTEM_ALARM = "topId_message_system_alarm";

    /**
     * 系统报警 - 定时任务tag
     */
    public static final String TAGID_MESSAGE_SYSTEM_ALARM_CRON = "tagId_message_system_alarm_cron";

    /**
     * 系统报警 - 消费者
     */
    public static final String GID_MESSAGE_ALARM_CONSUMER = "gId_message_system_alarm";
}
