package com.naiterui.ehp.bs.recommend.constant;


public class AiSceneConstant {

    public static final String PRESCRIPTION_ISSUANCE = "prescription_issuance";

    public static final String TRIGGER_SERVICE = "triggerService";

    public static final String PRESCRIPTION_SCENE_SERVICE = "prescriptionSceneService";

    public static final String BIZ_TYPE_CHAT = "chat";

    public static final String AI_BUY_NOW = "[立即购买]";

    public static final String AI_CONVERT_ARTIFICIAL = "[转人工]";

    public static final String ALREADY_AI_CONVERT_ARTIFICIAL = "[已转人工]";

    public static final String DRUG_INFORMATION_TAG = "[药品信息]";
    public static final String CHINESE_MEDICATION_PRESCRIPTION_STR = "中药处方";

    public static final String AI_SUPPLEMENTARY_MEDICAL_RECORDS = "[补充诊疗记录]";

    public static final String AI_CHANGE_FOLLOWUP_VISIT = "[修改复诊日期]";

    public static final String AI_CHANGE_FOLLOWUP_OK = "[确定]";

    public static final String AI_APPOINTMENT_REGISTRATION = "[去预约挂号]";

    public static final String AI_INQUIRE_DOCTOR = "[问诊医生]";

    public static final String AI_SUPPLEMENTARY_FOLLOWUP_DATE = "[填写下次复诊日]";

    public static final Integer FIRST_ROUNDS = 1;

    public static final Integer SECOND_ROUNDS = 2;

    public static final Integer DEFAULT_TIMES = 1;

    /**
     * 被动服务
     */
    public static final Integer PASSIVE_SERVICE = 0;

    /**
     * 主动服务
     */
    public static final Integer ACTIVE_SERVICE = 1;

    /**
     * 打开处方待购ai智能体缓存开关
     */
    public static final Integer OPEN_PRE_WAIT_BUY_AI_AGENT_SERVICE_SWITCH = 1;

    /**
     * 关闭处方待购ai智能体缓存开关
     */
    public static final Integer CLOSE_PRE_WAIT_BUY_AI_AGENT_SERVICE_SWITCH = 2;

    public static final String SAVE_PRE_WAIT_BUY_AI_SCENE_KEY = "SAVE:PRE_WAIT_BUY:AI_SCENE_%s";

    public static final String PRE_WAIT_BUY_AI_AGENT_TRIGGER_SERVICE_MSG_IDS_KEY = "pre_wait_buy_ai_agent_trigger_service_msg_%s";

    public static final String ALL_NOT_SERVICE = "全不服务";
    public static final String NOT_IM_ACTIVE_SERVICE = "不可IM主动服务";
    public static final String NOT_IM_PASSIVE_SERVICE = "不可IM被动服务";
    public static final String NOT_SMS_SERVICE = "不可短信服务";
    public static final String NOT_PHONE_SERVICE = "不可电话服务";
    public static final String ALL_SERVICE = "全部服务";

    public static final String DECISION_MAKER = "decisionMaker";
}
