package com.drstrong.health.message.constants;

/**
 * 短信消息常量类
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/6/10
 */
public interface SmsConstant {

    /**
     * 短链接key前缀
     */
    String SMS_SHORT_URL_BD = "SMS:SHORT:URL:BD_PULL_NEW_";

    /**
     * 过期时间
     */
    Long FAILURE_TIME = 2592000L;

    /**
     * 过期时间
     */
    Long NINETY_FAILURE_TIME = 7776000L;

    /**
     * 患者就诊通知
     */
    String PATIENT_NOTICE = "10051";

    /**
     * 患者查看治疗方案（购买治疗方案） -- 废弃，使用 10073
     */
    @Deprecated
    String PATIENT_TREATMENT_NOTICE_NOTICE = "10070";

    /**
     * 新患者邀请就诊（通知患者进行线上就诊）
     */
    String NEW_PATIENT_INVITE_NOTICE = "10071";

    /**
     * 患者查看用药建议 -- 废弃，使用 10073
     */
    @Deprecated
    String PATIENT_MEDICATION_ADVICE = "10072";

    /**
     * 患者查看治疗方案或用药建议 -- 最新
     */
    String PATIENT_TREATMENT_MEDICATION_SMS = "10073";

    /**
     * 通知患者查看处方
     */
    String NOTICE_PATIENT_VIEW_PRESCRIPTION_SMS = "10074";

    /**
     * 职业女性触达发放消息
     */
    String WOMEN_REACH_SMS = "10075";

    /**
     * 医生接诊，通知患者 原10066 修改 模板为 10082
     */
    String DOCTOR_CONSULT_NOTICE = "10082";

    /**
     * 复诊日期-未确认
     */
    String NOTICE_PATIENT_UN_CONFIRM_SMS = "10077";

    /**
     * 复诊跟踪
     */
    String NOTICE_PATIENT_FOLLOWUP_TASK_SMS = "10079";

    /**
     * 复诊提醒
     */
    String NOTICE_PATIENT_FOLLOWUP_REMIND_SMS = "10078";

    /**
     * 补充诊疗
     */
    String NOTICE_PATIENT_SUPPLEMENT_SMS = "10076";

    /**
     * 患者提交电话/视频咨询申请（支付后），立即发送短信给医生【废弃，使用10093】
     */
    @Deprecated
    String PATIENT_APPLY_CONSULT_RESERVATION_NOTICE = "10086";

    /**
     * 电话咨询时间已确认（第一次）
     */
    String CONSULT_RESERVATION_TIME_CONFIRM_NOTICE = "10087";

    /**
     * 电话咨询时间已调整
     */
    String CONSULT_RESERVATION_TIME_ADJUST_NOTICE = "10088";

    /**
     * 电话确认时间前5分钟，通知患者
     */
    String CONSULT_RESERVATION_TIME_PATIENT_NOTICE = "10089";

    /**
     * 电话确认时间前5分钟，通知医生【废弃，使用10096】
     */
    @Deprecated
    String CONSULT_RESERVATION_TIME_DOCTOR_NOTICE = "10090";

    /**
     * 电话咨询还剩下最后1min，提醒患者
     */
    String CONSULT_RESERVATION_TIME_LAST_MINUTE_PATIENT_NOTICE = "10091";

    /**
     * 电话咨询还剩下最后1min，提醒医生
     */
    String CONSULT_RESERVATION_TIME_LAST_MINUTE_DOCTOR_NOTICE = "10092";

    /**
     * 患者发起咨询申请（支付后），推送短信提醒医生确认申请
     */
    String PATIENT_APPLY_CONSULT_RESERVATION_NOTICE_NEW = "10093";

    /**
     * 视频咨询第一次确认时间，推送短信提醒患者咨询已确认
     */
    String VIDEO_CONSULT_RESERVATION_TIME_CONFIRM_NOTICE = "10094";

    /**
     * 视频咨询调整时间，推送短信提醒患者咨询时间已调整
     */
    String VIDEO_CONSULT_RESERVATION_TIME_ADJUST_NOTICE = "10095";

    /**
     * 咨询将在5分钟后开始，提醒医生咨询即将开始
     */
    String CONSULT_RESERVATION_TIME_DOCTOR_NOTICE_NEW = "10096";

    /**
     * 视频咨询将在5分钟后开始，提醒患者
     */
    String VIDEO_CONSULT_RESERVATION_TIME_PATIENT_NOTICE = "10097";

    /**
     * 视频咨询已开始，医生已进入视频，提醒患者进入
     */
    String VIDEO_CONSULT_START_NOTICE = "10098";
}
