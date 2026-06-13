package com.naiterui.ehp.bs.recommend.constant;


/**
 * @author zzw
 * @since 2025/5/8
 */
public class AdvanceMedicalRecordConstant {

    public static final String REMIND_DOCTOR_CHECK_ADVANCE_MEDICAL_RECORD_DESC = "请提醒医生至【医生工作台-预病历待办】中审核";

    public static final String ADVANCE_MEDICAL_RECORD_PROCESSED = "医生已开具处方，请通知患者查收短信或扫码支付。";

    public static final String MEDICATION_RECOMMENDATION_IM_TITLE = "用药建议";

    public static final String MEDICATION_RECOMMENDATION_IM_MESSAGE = "请点击尽快查看，有效期%s天。";

    public static final Integer MEDICATION_RECOMMENDATION_EXPIRED_TIME = 3;

    public static final String PRESCRIPTION_CODE_URL = "prescription?prescriptionSn=%s&source=27&redirect=2&doctorId=%d";

    public static final Integer ARM_NO_SEND_STATE = 0;

    public static final Integer ARM_ALREADY_SEND_STATE = 1;

    public static final Integer ARM_ALREADY_RECEIVE_STATE = 1;

    public static final Integer MEDICATION_SUPPLEMENT_DESCRIBE_MAX_LENGTH = 200;

    public static final String MEDICATION_ADVICE_HAS_BEEN_CANCELED_DEFAULT_IMAGE_URL = "https://file.drstrong.cn/frontend/wechatApplet/v1.0.0/static/images/presciption/invalid.png";

    public static final String MEDICATION_ADVICE_HAS_BEEN_CLAIMED_DEFAULT_IMAGE_URL = "https://file.drstrong.cn/frontend/wechatApplet/v1.0.0/static/images/presciption/alreadyClaimed.png";

}
