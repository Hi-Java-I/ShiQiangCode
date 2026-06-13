package com.drstrong.health.assistant.constant;

public class MsgContentConstant {

    /**
     * 患者私聊BD，超过15分钟无人回复，生成BD回复工单时，群聊中推送默认安抚文案
     */
    public final static String PRIVATE_CHAT_MSG_TO_PATIENT = "您好，我是医生助手，您的消息已收到，请耐心等待一下哦，我这边会尽快给您回复的，请您注意消息查收~";
    public final static String PRIVATE_CHAT_MSG_TO_BD = "系统提醒：患者消息未回复，请尽快处理";
    public final static String PRIVATE_CHAT_MSG_TO_DA = "系统提醒：患者消息未回复，请尽快处理";
    public final static String GROUP_CHAT_TITLE = "%s医生云工作室";

    /**
     * 复诊提醒模板ID
     */
    public static final Integer FOLLOW_UP_REMINDER_TEMPLATE_ID = 32;


    /**
     * 医生私聊BD，超过15分钟无人回复，生成BD回复工单时，群聊中推送默认安抚文案
     */
    public final static String DOCTOR_PRIVATE_CHAT_MSG_TO_DOCTOR = "医助可能在忙，系统正在催促，请稍后，如果急事，请直接电话呼叫医助";
    public final static String DOCTOR_PRIVATE_CHAT_MSG_TO_BD = "系统提醒：医生消息未回复，请尽快处理";
    public final static String DOCTOR_PRIVATE_CHAT_MSG_TO_DA = "系统提醒：医生消息未回复，请尽快处理";

    public static final Integer PATIENT_PUSH_PLATFORMID = 2;

    public static  String ONLINE_CONSULTATION = "线上";

    public static  String OUTPATIENT_SERVICE = "门诊";

    public static  String CONSULTATION_REMINDER_MSG = "请及时%s复诊，复诊日期：%s。";

    public final static String PRESCRIPTION_NOT_PAY_TO_PATIENT = "%s先生/女士，您好！处方购买方法：点击按钮“购买处方”—填写地址—提交支付订单。直接快递到家！在用药期间有任何问题及时与医生沟通。";
    public final static String PRESCRIPTION_NOT_PAY_TO_BD = "%s医生向%s患者开具了处方，已立即生成工单，请联系患者及时购买电子处方，处方效期24小时。";

}
