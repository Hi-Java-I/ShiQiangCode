package com.drstrong.health.common.constant;

/**
 * @author xushaohua
 * @since 2022/6/30
 */
public class BacklogConstant {

    /**
     * 0预约状态 0：待医生确认 1：已完成  2：已取消 3：待接诊 4：待开方 5：待患者确认  新流程状态 21：待医生确认  22：待患者确认 23：待就诊 24：已就诊  25：已失效  29：已过期
     */
    public static final Integer REVERSE_STATE_TO_BE_CONTACTED = 0;

    /**
     * 预约状态 0：待医生确认 1：已完成  2：已取消 3：待接诊 4：待开方 5：待患者确认  新流程状态 21：待医生确认  22：待患者确认 23：待就诊 24：已就诊  25：已失效  29：已过期
     */
    public static final Integer REVERSE_STATE_CONTACTED = 1;

    /**
     * 预约状态 0：待医生确认 1：已完成  2：已取消 3：待接诊 4：待开方 5：待患者确认  新流程状态 21：待医生确认  22：待患者确认 23：待就诊 24：已就诊  25：已失效  29：已过期
     */
    public static final Integer REVERSE_STATE_TO_CONSULT = 3;

    /**
     * 预约状态 0：待医生确认 1：已完成  2：已取消 3：待接诊 4：待开方 5：待患者确认  新流程状态 21：待医生确认  22：待患者确认 23：待就诊 24：已就诊  25：已失效  29：已过期
     */
    public static final Integer REVERSE_STATE_TO_PRESCRIBE = 4;

    /**
     * 预约状态 0：待医生确认 1：已完成  2：已取消 3：待接诊 4：待开方 5：待患者确认  新流程状态 21：待医生确认  22：待患者确认 23：待就诊 24：已就诊  25：已失效  29：已过期
     */
    public static final Integer REVERSE_STATE_CANCELLED = 5;

    /**
     * 待办状态 0：待处理  1：已处理  2：失效
     */
    public static final Integer BACKLOG_STATUS_TODO = 0;

    /**
     * 待办title: 分享病例
     */
    public static final String BACKLOG_TITLE_DOCTOR_SHARE_CASES = "病例方案待审核";

    /**
     * 待办内容: 分享病例
     */
    public static final String BACKLOG_CONTENT_DOCTOR_SHARE_CASES = "【%s医生团队】%s医生给您发送了%s患者的病例方案，请审核。";

    /**
     * 待办状态 0：待处理  1：已处理  2：失效
     */
    public static final Integer BACKLOG_STATUS_DONE = 1;
    /**
     * 待办状态 0：待处理  1：已处理  2：失效
     */
    public static final Integer BACKLOG_STATUS_EXPIRE = 2;

    /**
     * 业务状态 0：无状态 默认值    根据不同业务设定
     * 预约挂号时：1：待确认  2：待就诊  3：待开方
     */
    public static final Integer BACKLOG_BUSINESS_STATUS_EMPTY = 0;

    /**
     * 业务状态 0：无状态 默认值    根据不同业务设定
     * 预约挂号时：1：待确认  2：待就诊  3：待开方
     */
    public static final Integer BACKLOG_BUSINESS_STATUS_TO_CONFIRM = 1;

    /**
     * 业务状态 0：无状态 默认值    根据不同业务设定
     * 预约挂号时：1：待确认  2：待就诊  3：待开方
     */
    public static final Integer BACKLOG_BUSINESS_STATUS_TO_CONSULT = 2;

    /**
     * 业务状态 0：无状态 默认值    根据不同业务设定
     * 预约挂号时：1：待确认  2：待就诊  3：待开方
     */
    public static final Integer BACKLOG_BUSINESS_STATUS_TO_PRESCRIBE = 3;

    /**
     * 待办人类型  0：医生的待办   1 : 医助的待办
     */
    public static final Integer BACKLOG_OWNER_TYPE_DOCTOR = 0;

    /**
     * 待办人类型  0：医生的待办   1 : 医助的待办
     */
    public static final Integer BACKLOG_OWNER_TYPE_DA = 1;

    /**
     * 待办人类型  0：医生的待办   1 : 医助的待办
     */
    public static final Integer PRIORITY_DEFAULT = 1;

    /**
     * 医生团队医生代接诊代办处理类型 0：拒绝 1：接诊
     */
    public static final Integer REJECT_CONSULT = 0;
    public static final Integer ACCEPT_CONSULT = 1;

    /**
     * 医生团队医生代接诊业务类型 1:拒绝接诊  对应代办businessStatus
     */
    public static final Integer BUSINESS_STATUS_ACCEPT_CONSULT = 1;


    /**
     * 待办标题: 待确认  待就诊  待开方
     */
    public static final String BACKLOG_TITLE_TO_CONFIRM = "复诊预约待确认";

    /**
     * 待办标题: 待确认  待就诊  待开方
     */
    public static final String BACKLOG_TITLE_TO_CONSULT = "复诊预约待就诊";

    /**
     * 待办标题: 待确认  待就诊  待开方
     */
    public static final String BACKLOG_TITLE_TO_PRESCRIBE = "复诊预约待开方";

    /**
     * 待办内容，只有患者姓名
     */
    public static final String BACKLOG_CONTENT_TEMPLATE = "患者：%s";
    /**
     * 待办内容，患者姓名 性别 年龄
     */
    public static final String BACKLOG_CONTENT_TEMPLATE_WITH_GENDER_AGE = "患者：%s %s %s";

    /**
     * 待办标题: 医生待接诊
     */
    public static final String BACKLOG_TITLE_DOCTOR_ACCEPT_CONSULT = "问诊待接诊";
    /**
     * 待办标题: 患者申请续方
     */
    public static final String BACKLOG_TITLE_PATIENT_APPLY_XUFANG = "续方申请待处理";

    /**
     * 待办标题: 医生银行卡
     */
    public static final String BACKLOG_TITLE_DOCTOR_BIND_BANK_CARD = "立即绑定银行卡，确保服务费正常发放。";

    /**
     * 待办标题: 结算协议
     */
    public static final String BACKLOG_TITLE_DOCTOR_CONFIRM_SETTLEMENT_AGREEMENT = "结算协议有更新，为确保打款正常，请尽快确认。";

    /**
     * 待办标题: 亲属卡授权协议
     */
    public static final String BACKLOG_TITLE_DOCTOR_CONFIRM_RELATIVITY_CARD_AGREEMENT = "亲属卡授权协议有更新，为确保打款正常，请尽快确认。";

    /**
     * 待办标题: 确认复诊日期
     */
    public static final String BACKLOG_TITLE_APPOINTMENT_CONFIRM = "确认复诊日期";

    /**
     * 待办标题: 医生人脸识别
     */
    public static final String BACKLOG_TITLE_DOCTOR_FACIAL_RECOGNITION = "税务注册待完成企业绑定";

    /**
     * 待办内容: 医生人脸识别
     */
    public static final String BACKLOG_CONTENT_DOCTOR_FACIAL_RECOGNITION = "因政策要求，税务注册需通过人脸识别完成企业绑定。为不影响后续税务事项，请尽快认证。";

    /**
     * 待办标题: 税务相关合同更新
     */
    public static final String BACKLOG_TITLE_DOCTOR_TAX_UPDATE = "税务相关合同更新";

    /**
     * 待办内容: 税务相关合同更新
     */
    public static final String BACKLOG_CONTENT_DOCTOR_TAX_UPDATE = "税务相关合同有更新，为不影响收入结算，请尽快确认。";

    /**
     * 待办内容，患者添加了复诊日期，请确认
     */
    public static final String BACKLOG_CONTENT_APPOINTMENT_CONFIRM = "%s患者添加了复诊日期，请确认";

    /**
     * 待办标题: 协定方审核
     */
    public static final String BACKLOG_TITLE_PRESCRIPTION_AUDIT = "协定方《%s》待审核，请尽快处理";

    /**
     * 预病历待办
     */
    public static final String ADVANCE_MEDICAL_RECORD_CONTENT = "医助已填写患者%s的预病历，请确认是否开方。";

    /**
     * 待办内容: 问诊中待回复
     */
    public static final String BACKLOG_CONTENT_UNDER_CONSULTATION_WAIT_FOR_REPLY = "患者%s向您发送了一条消息。";

    /**
     * 待办内容: 续方
     */
    public static final String BACKLOG_CONTENT_XUFANG = "患者%s向您发起续方申请，请尽快处理。";

    /**
     * 医生团队待接诊代办标题
     */
    public static final String BACKLOG_TITLE_DOCTOR_TEAM_CONSULT = "%s问诊待接诊";

    public static final String BACKLOG_CONTENT_DOCTOR_ACCEPT_CONSULT = "患者%s向您发起了图文咨询服务，请在48小时内接诊，超时将自动拒诊。";

    public static final String BACKLOG_CONTENT_DOCTOR_TEAM_CONSULT = "患者%s向%s发起了图文咨询服务，请在48小时内接诊，超时将自动拒诊。";

    /**
     * 电话咨询待办内容
     */
    public static final String BACKLOG_CONTENT_PHONE_CONSULT = "患者%s向您发起了电话咨询服务，请在24小时内接诊并确认咨询时间，超时将自动退款。";

    /**
     * 视频咨询待办内容
     */
    public static final String BACKLOG_CONTENT_VIDEO_CONSULT = "患者%s向您发起了视频咨询服务，请在24小时内接诊并确认咨询时间，超时将自动退款。";
}
