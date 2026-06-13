package com.naiterui.ehp.bs.patient.utils.message;

public interface OfflineMessageConstant {


    /**
     * 普通消息
     */
    int COMMON = 20000;
    /**
     * 线上病历
     */
    int ONLINE_EMR = 21003;
    /**
     * 处方
     */
    int CHINESE_RECOMMEND = 22001;
    int WESTERN_RECOMMEND = 22002;
    int HEALTH_RECOMMEND = 22003;

    /**
     * 联合处方消息
     */
    int PRESCRIPTION_INSTANCE = 22110;
    /**
     * 病情咨询
     */
    int ILLNESS_CONSULTING = 21001;
    /**
     * 续方失败
     */
    int REMAIN_RECOMMEND_FAILED = 22005;
    /**
     * 医生随访
     */
    int DOCTOR_SURVEY = 23001;
    /**
     * 医助随访
     */
    int HEALTH_ASSISTANT_SURVEY = 23002;
    /**
     * 医生指导意见
     */
    int DOCTOR_GUIDANCE = 23004;
    /**
     * 支付订单消息
     */
    int PAYMENT_NOTICE = 24000;
    /**
     * 处方作废
     */
    int RECOMMEND_INVALID = 22004;
    /**
     * 医生发给患者的复诊提醒
     */
    int RE_CONSULT_REMIND_TO_PATIENT = 23006;
    /**
     * 发起付费问诊,未支付
     */
    int PATIENT_START_CONSULT_1H_NOT_PAY = 50002;
    /**
     * 发起付费问诊,超时未支付
     */
    int PATIENT_START_CONSULT_TIMEOUT_NOT_PAY = 50003;
    /**
     * 医生48小时内未接诊（付费）
     */
    int DOCTOR_ACCEPT_CONSULT_TIMEOUT = 50011;
    /**
     * 医生48小时内未接诊（免费）
     */
    int DOCTOR_ACCEPT_FREE_CONSULT_TIMEOUT = 50010;
    /**
     * 医生接诊
     */
    int DOCTOR_ACCEPT_CONSULT = 50012;
    /**
     * 医生接诊（付费）,直到结束未回复患者
     */
    int DOCTOR_ACCEPT_CONSULT_BUT_NOT_REPLY = 50014;
    /**
     * 医生接诊（免费）,直到结束未回复患者
     */
    int DOCTOR_ACCEPT_FREE_CONSULT_BUT_NOT_REPLY = 50013;
    /**
     * 医生拒诊（免费）
     */
    int DOCTOR_REJECT_FREE_CONSULT = 50015;
    /**
     * 医生拒诊（付费）
     */
    int DOCTOR_REJECT_CONSULT = 50016;
    /**
     * 问诊结束
     */
    int CONSULT_END = 25002;


    /**
     * 医生助手随访
     */
    int DOCTOR_ASSISTANT_SURVEY = 23008;

    /**
     * 问诊提醒
     */
    int CONSULT_REMIND_CONTENT = 50101;
}
