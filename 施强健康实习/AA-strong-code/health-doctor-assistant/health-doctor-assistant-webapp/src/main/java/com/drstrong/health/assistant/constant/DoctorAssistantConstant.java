package com.drstrong.health.assistant.constant;

/**
 * 常量类
 *
 * @author xushaohua
 * @since 2022-4-27
 */
public class DoctorAssistantConstant {

    /**
     * 线下处方前缀
     */
    public static final String OFFLINE_PRES_PREF = "HR";

    /**
     * 线上处方前缀
     */
    public static final String ONLINE_PRES_PREF = "R";

    /**
     * 健康辅助方前缀
     */
    public static final String HEALTH_PRES_PREF = "H";

    /**
     * 患者+名称
     */
    public static final String PATIENT_NAME = "患者%s";

    /**
     * 医生+名称
     */
    public static final String DOCTOR_NAME = "医生%s";

    public static final String DOCTOR_ROLE_NAME_PLACEHOLDER = "医生-%s";

    public static final String BD_ROLE_NAME_PLACEHOLDER = "BD-%s";

    public static final String DA_ROLE_NAME_PLACEHOLDER = "健管-%s";

    public static final String DH_ROLE_NAME_PLACEHOLDER = "医生学生-%s";

    /**
     * 随访待确认工单
     */
    public static final String FOLLOWUP_PLAN_TO_BECONFIRMED_WORDS = "处方%s用药开始，待确认多个并行随访计划";



    public static final String FOLLOWUP_PLAN_TO_Efficacy_Tracking="处方%s药品服用中，待进行第%s次疗效跟踪";

    /**
     * 复诊提醒名称
     */
    public static final String SCHEDULE_THEMENAME_TEMPLATE = "用药时间%s到期-患者%s";


    /**
     * 复诊提醒工单
     */
    public static final String REMINDER_CREATE_EVENT_WORDS = "处方%s用药周期即将结束，待提醒患者复诊";

    /**
     * 接诊
     */
    public static final String TO_BE_RECEIVED_CREATE_EVENT_WORDS = "%s患者发起问诊，%s医生未接诊";

    /**
     * 群名称
     */
    public static final String GROUP_NAME = "%s医生和%s患者";

    /**
     * 续方申请工单 - 工单任务文案
     */
    //public static final String RENEWAL_APPLICATION_TASK = "%s患者申请了续方%s，请通知医生处理";
    public static final String RENEWAL_APPLICATION_TASK = "%s患者申请了续方，请通知医生处理";

    /**
     * 自动续方-库存不足文案
     */
    public static final String STOCK_NOT_ENOUGH_TASK = "%s患者申请了续方，有药品库存不足%s，请通知%s医生更换药品。";

    /**
     * 签收工单 - 工单任务文案
     */
    public static final String SIGN_TASK= "%s患者%s药品物流已签收，待确认并告知服药";

    /**
     * 复诊提醒工单 - 工单任务文案
     */
    @Deprecated
    public static final String FOLLOW_UP_REMIND_TASK = "“%s”(患者)的用药周期即将结束，请尽快提醒患者复诊";

    /**
     * 复诊提醒工单 - 工单title文案(新)
     */
    public static final String FOLLOW_UP_REMIND_WORK_ORDER_NEW_TASK = "医生明日有 %s 名复诊患者，生成BD工单";

    /**
     * 复诊提醒工单 - 工单代办文案(新)
     */
    public static final String FOLLOW_UP_REMIND_NEW_TASK = "%s医生明日复诊人数为 %s 位，请协助患者向医生确认明日是否能正常复诊。";

    /**
     * 复诊提醒工单 - 工单任务文案(新)
     */
    public static final String FOLLOW_UP_REMIND_WORK_ORDER_TASK_NEW_TASK = "%s医生明日复诊人数为 %s 位，请协助患者向医生确认明日是否能正常复诊。";

    /**
     * 复诊提醒工单 - 流程标题
     */
    public static final String FOLLOW_UP_REMIND_PROCESS_TITLE = "%s患者的用药周期即将结束，推送工单";

    /**
     * 导诊咨询工单任务
     */
    public static final String GUIDE_CONSULT_WORK_ORDER_TASK_DESC = "%s患者向你发送了一条导诊咨询";

    /**
     * 疗效判断工单 - 工单任务文案
     */
    public static final String EFFECTIVENESS_WORK_ORDER_TASK_DESC = "%s患者的处方用药结束，请判定疗效";


    /**
     * 私聊工单 - 工单任务文案
     */
    public static final String PRIVATE_CHAT_STR = "%s患者向你发送了一条私聊";

    /**
     * 代购工单 - 工单任务文案
     */
    //public static final String TO_BE_PAY = "%s医生向%s患者开具了一个%s，仍未购买";
//    public static final String TO_BE_PAY = "%s医生向%s患者开具了一个处方，仍未购买";
    public static final String TO_BE_PAY = "%s医生向%s患者开具了处方，已立即生成工单，请联系患者及时购买电子处方，处方效期%s小时。";

    public static final String PATIENT_REGISTER_FILL_HEALTH_INFO = "%s医生新增%s患者，3小时仍然未建档";

    public static final String FOLLOWING_PUSH_WORK_ORDER_TASK_DESC = "随访计划%d待推送第%d次疗效跟踪";

    public static final String FOLLOWING_WORK_ORDER_TASK_DESC = "随访计划%d待跟进第%d次疗效跟踪";

    public static final String TOBE_RECEIVED_WORK_ORDER_TASK_DESC = "%s患者发起了问诊，请前去处理";

    public static final String BD_FOLLOW_CREATE_WORK_ORDER_TASK_DESC = "%sBD在%s医生私聊中需要协助【%s】";

    public static final String DOCTOR_PRIVATE_CHAT_CREATE_TASK_DESC = "%s医生向你发送了一条私聊";

    public static final String NEW_FOLLOWING_WORK_ORDER_TASK_DESC = "疗效跟踪患者用药感受较差，请尽快跟进患者情况";

    public static final String FOLLOWING_FEEDBACK_WORK_ORDER_TASK_DESC = "%s患者选择疗效为无效，请人工跟进是否有效";

    public static final String RECOM_PRESCRIPTION_NOT_PASS_PROCESS_TITLE = "医生自荐推荐处方审核未通过，生成BD工单";

    public static final String RECOM_PRESCRIPTION_NOT_PASS_REASON_TASK_DESC = "%s医生的推荐处方审核未通过，请及时跟进。";

    public static final String RECOMMENDED_PRESCRIPTION_NOT_PASS_REASON = "未通过原因：%s";

    public static final String RECOMMENDED_PRESCRIPTION_NOT_PASS_TASK_TITLE = "推荐处方审核未通过";


    public static final String DOCTOR_REGISTER_ASSISTANT_TASK_DESC="欢迎%s医生加入，请告知医助身份及平台相关服务";

    public static final String DOCTOR_REGISTER_BD_TASK_DESC="已尝试多次联系%s医生未触达，请协助联系医生告知平台医助身份以及提供的全病程服务";

    public static final String REQUIRE_FOLLOW_BIND_DOCTOR_TRACE="%s患者绑定%s医生";

    public static final String REQUIRE_FOLLOW_CONSULT_TRACE_PATIENT_TYPE_START="%s患者向%s医生发起问诊";

    public static final String REQUIRE_FOLLOW_CONSULT_TRACE_DOCTOR_TYPE_START="%s医生向%s患者发起问诊";

    public static final String REQUIRE_FOLLOW_CONSULT_TRACE_DA_TYPE_START="%s医助向%s患者-%s医生发起问诊";

    public static final String REQUIRE_FOLLOW_CONSULT_TRACE_PATIENT_TYPE_ACCEPT="%s患者接受问诊";

    public static final String REQUIRE_FOLLOW_CONSULT_TRACE_DOCTOR_TYPE_ACCEPT="%s医生接诊";

    public static final String REQUIRE_FOLLOW_RECOMMEND_TRACE_TYPE_NEW="%s医生开具处方";

    public static final String REQUIRE_FOLLOW_RECOMMEND_TRACE_TYPE_INVALID="%s医生作废处方";

    public static final String REQUIRE_FOLLOW_RECOMMEND_TRACE_TYPE_ORDER_BUY="%s患者已购买处方";

    public static final String PHONE_CONSULT_CONFIRM_WORK_ORDER_TASK_DESC = "%s患者向%s医生发起了电话咨询，请尽快与医生沟通后帮医患确认咨询时间（患者期望时间：%s）。";

    public static final String VIDEO_CONSULT_CONFIRM_WORK_ORDER_TASK_DESC = "%s患者向%s医生发起了视频咨询，请尽快与医生沟通后帮医患确认咨询时间（患者期望时间：%s）。";

    public static final String PHONE_CONSULT_CONFIRM_WORK_ORDER_PROCESS_TITLE = "电话咨询待通话";

    public static final String PHONE_CONSULT_CONFIRM_WORK_ORDER_PROCESS_CONTENT = "患者%s与您预约的电话咨询时间为：%s，请在确认咨询时间内拨打电话给患者。";

    public static final String VIDEO_CONSULT_CONFIRM_WORK_ORDER_PROCESS_TITLE = "视频咨询待视频";

    public static final String VIDEO_CONSULT_CONFIRM_WORK_ORDER_PROCESS_CONTENT = "患者%s与您预约的视频咨询时间为：%s，请在确认咨询时间内拨打视频给患者。";
}
