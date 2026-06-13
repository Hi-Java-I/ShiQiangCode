package com.drstrong.health.common.constant;

/**
 * @author liping
 * @since 2021/12/28
 */
public class EventIdConstant {

    /**
     * 患者已支付问诊订单，超过1h医生未接诊
     */
    public static final String PAYMENT_CONSULT_DOCTOR_NOT_REPLY = "PaymentConsultDoctorNotReply";

    /**
     * 患者已发起免费问诊，超过1h医生未接诊
     */
    public static final String FREE_CONSULT_DOCTOR_NOT_REPLY = "FreeConsultDoctorNotReply";

    /**
     * 患者已支付问诊订单，医生拒绝接诊
     */
    public static final String PAYMENT_CONSULT_DOCTOR_REFUSE = "PaymentConsultDoctorRefuse";

    /**
     * 患者已发起免费问诊，医生拒绝接诊
     */
    public static final String FREE_CONSULT_DOCTOR_REFUSE = "FreeConsultDoctorRefuse";

    /**
     * 医生接诊开始后，1h内未开处方
     */
    public static final String CONSULT_DOCTOR_NOT_RECOM = "ConsultDoctorNotRecom";

    /**
     * 处方超30min未支付（处方状态为未购/已下单）
     */
    public static final String TIME_OUT_RECOM_NOT_BUY = "TimeOutRecomNotBuy";

    /**
     * 用药周期结束后24h发送疗效跟踪表
     */
    public static final String CURATIVE_EFFECT_FOLLOW = "CurativeEffectFollow";

    /**
     * 用药周期中（取中间值），提醒健管进行人工回访
     */
    public static final String NEED_TO_VISIT = "NeedToVisit";

    /**
     * 患者在单聊群中主动有提问
     */
    public static final String PATIENT_HAVE_QUESTION = "PatientHaveQuestion";


    /**
     * 患者24小时未评价问诊
     */
    public static final String PATIENT_NOT_EVALUATE_CONSULT = "PatientNotEvaluateConsult";

    /**
     * 患者首次注册填写健康档案
     */
    public static final String PATIENT_REGISTER_FILL_HEALTH_INFO= "PatientRegisterFillHealthInfo";

    /**
     * 超过2h预约单未联系
     */
    public static final String APPOINTMENT_CONTACT = "AppointmentContact";

    /**
     * 线下处方已上传，待生成随访计划
     */
    public static final String OFFLINE_PRESCRIPTION = "OfflinePrescripton";

    /**
     * 药品签收，用药提醒
     */
    public static final String DRUG_RECEIPT = "DrugReceipt";
    /**
     * 量表待填写
     */
    public static final String SCALE_TO_COMPLETED = "ScaleToCompleted";

    /**
     * 复诊提醒
     */
    public static final String FOLLOW_UP_REMINDER = "FollowupReminder";


    /**
     *  用药中期
     */
    public static final String DRUG_MIDDLE = "DrugMiddle";

    /**
     *  用药结束
     */
    // public static final String DRUG_END = "DrugEnd";

    /**
     * 处方患者发起退款
     */
    public static final String REFUND_TO_CONFIRMED = "RefundToConfirmed";

}
