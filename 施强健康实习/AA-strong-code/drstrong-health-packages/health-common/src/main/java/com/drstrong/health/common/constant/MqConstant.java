package com.drstrong.health.common.constant;

/**
 * @description: MQ相关常量配置
 * @author: xushaohua
 * @date: 2021-8-31
 */
public class MqConstant {

    /**
     * afterSend topic
     */
     public static final String IM_AFTER_SEND_TOPIC = "imAfterSendTopic";

    /**
     * consumer group
     */
    public static final String IM_CONSUMER_AFTER_SEND = "imConsumerAfterSend";

    /**
     * assistantSwitch topic
     */
     public static final String IM_ASSISTANT_SWITCH_TOPIC = "imAssistantSwitchTopic";

    /**
     * assistantSwitch group
     */
    public static final String IM_ASSISTANT_SWITCH_CONSUMER = "imAssistantSwitchConsumer";

    /**
     * deal file topic
     */
     public static final String IM_FILE_TOPIC = "imFileTopic";

    /**
     * consumer group
     */
    public static final String IM_CONSUMER_FILE = "imConsumerFile";


    /**
     * 转发到微信公众号topic
     */
     public static final String IM_WECHAT_TOPIC = "imWechatTopic";

    /**
     * 转发到微信公众号消费群组
     */
    public static final String IM_WECHAT_CONSUMER_GROUP = "imWechatConsumerGroup";

    /**
     * 医助工单topic
     */
     public static final String TOPID_DOCTOR_ASSISTANT_WORK_ORDER = "topId_doctor_assistant_work_order";

    /**
     * 随访topic
     */
     public static final String TOPID_FOLLOW_UP_PLAN = "topId_follow_up_plan";


    /**
     * 医助生成工单通用TAG
     */
    public static final String TAGID_WORK_ORDER_GENERATE  = "tagId_work_order_generate";

    /**
     * 医助工单失效通用TAG
     */
    public static final String TAGID_WORK_ORDER_EXPIRE  = "tagId_work_order_expire";

    /**
     * 随访通用TAG
     */
    public static final String TAGID_FOLLOW_UP_PLAN  = "tagId_follow_up_plan_tag";

    /**
     * 随访TAG
     */
    public static final String TAGID_FOLLOW_UP_PLAN_DELAY = "tagId_follow_up_plan_delay";

    /**
     * tag：医生1小时未接诊
     * 延时消息
     * 触发场景1：患者已支付问诊订单，超过1h医生未接诊
     * 触发场景1：患者已发起免费问诊，超过1h医生未接诊
     */
    public static final String TAGID_DOCTOR_ASSISTANT_NO_REPLY_COMPLETE  = "tagId_doctor_assistant_no_reply_complete";

    /**
     * tag：医生1小时未接诊(发送健管工单)
     * 延时消息
     * 触发场景1：患者已支付问诊订单，超过1h医生未接诊
     * 触发场景1：患者已发起免费问诊，超过1h医生未接诊
     */
    public static final String TAGID_DOCTOR_ASSISTANT_NO_REPLY_COMPLETE_TO_DA  = "tagId_doctor_assistant_no_reply_complete_to_da";

    /**
     * tag：医助帮助患者发起付费问诊，问诊付费后
     * 触发场景：医助帮助患者发起付费问诊，患者付BacklogMqMsg费后，需要发送就医记录至群聊中
     */
    public static final String TAGID_PATIENT_PAY_FOR_ASSISTANT_HELP_CONSULT = "tagId_patient_pay_for_assistant_help_consult";

    /**
     * 待办tag：此tag不再用来区分业务场景，所有业务场景共用这一个tag
     */
    public static final String TAGID_BACKLOG_CURE_RESERVE = "tagId_backlog_cure_reserve";

    /**
     * 日程生成tag
     */
    public static final String TAGID_SCHEDULE_GENERATE = "tagid_schedule_generate";
    /**
     * 日程修改（包括删除）tag
     */
    public static final String TAGID_SCHEDULE_MODIFY = "tagid_schedule_modify";

    /**
     * BD消息群发
     */
    public static final String TAGID_BATCH_SEND = "tagId_batch_send";

    /**
     * BD日程处理
     */
    public static final String BD_SCHEDULE_HANDLE = "tagid_bd_schedule_handle";

    /**
     * BD日程处理
     */
    public static final String TAGID_EXPIRED_EXIT_GROUP = "tagId_expired_exit_group";


}
