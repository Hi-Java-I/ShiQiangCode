package com.drstrong.health.assistant.constants;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2024/7/4
 */
public class OperatorContentConstant {

    public static final String OPERATOR_CONTENT_KEY = "OPERATOR:CONTENT:%d";

    public static final String CONFIRM_AWARENESS_FROM = "%s %s 确认已知晓";

    public static final String CONFIRM_REVISITED_FROM = "%s %s 确认已复诊";

    public static final String CONFIRM_UNCONTACT_BD_JG_FROM = "%s %s 确认无法触达%s";

    public static final String CONFIRM_FOLLOWUP_TIME_UPDATE_FROM = "%s %s 修改为<br>%s ｜%s %s";

    public static final String CONFIRM_FOLLOWUP_TIME_BATCH_UPDATE_FROM = "%s %s 批量修改为<br>%s ｜%s %s";

    public static final String CONFIRM_FOLLOWUP_TIME_NO_NEED_FROM = "%s %s 修改为<br>无需复诊";

    public static final String CONFIRM_FOLLOWUP_TIME_BATCH_NO_NEED_FROM = "%s %s 批量修改为<br>无需复诊";

    public static final String CONFIRM_FOLLOWUP_TIME_DATE_FORMAT = "yyyy年MM月dd日";
    public static final String CONFIRM_FOLLOWUP_TIME_DATE_MORNING = "上午";
    public static final String CONFIRM_FOLLOWUP_TIME_DATE_AFTERNOON = "下午";
    public static final String CONFIRM_FOLLOWUP_TIME_REVISIT_TYPE_ONLINE = "线上问诊";
    public static final String CONFIRM_FOLLOWUP_TIME_REVISIT_TYPE_OFFLINE = "门诊就诊";


    /**
     * 完成条件表示
     */
    public static final String COMPLETE_MARK_CURE_RESERVE_ORDER = "1-0";

    /**
     * 处理过程枚举
     */
    public static final String CONFIRM_FOLLOWUP_TIME_DOCTOR_TO_WORK_ORDER_FROM = "%s更改%s医生为%s状态";
    public static final String CONFIRM_FOLLOWUP_TIME_PATIENT_UNCONTACT_TO_WORK_ORDER_FROM = "%s更改%s患者为%s状态";
    public static final String CONFIRM_FOLLOWUP_TIME_PATIENT_TO_WORK_ORDER_FROM = "%s更改%s患者为已确认状态";
    public static final String CONFIRM_FOLLOWUP_TIME_PATIENT_REVISITED_TO_WORK_ORDER_FROM = "%s更改%s患者为确认已复诊状态";
    public static final String CONFIRM_FOLLOWUP_TIME_UPDATE_PATIENT_TO_WORK_ORDER_FROM = "%s更改%s患者为已修改复诊日期状态，新复诊日期为%s";
    public static final String CONFIRM_FOLLOWUP_TIME_CHAT_FROM = "(沟通痕迹识别为%s)";
    public static final String CONFIRM_FOLLOWUP_TIME_IS_CANCEL_FROM = "无需复诊";

    /**
     * 健管处理过程枚举
     */
    public static final String CONFIRM_FOLLOWUP_TIME_AUTO_COMPLETE = "%s子工单，自动完成，触发条件为：非通过本工单修改复诊日期";
    public static final String CONFIRM_FOLLOWUP_TIME_MANUAL_COMPLETE = "健管点击完成%s子工单，操作为%s";

    /**
     * 是否有父类发送
     */
    public static final String OPERATOR_CONTENT_HAS_PARENT_KEY = "OPERATOR:CONTENT:HAS:PARENT:%d";

    public static final String CONFIRM_FOLLOWUP_TIME_MORNING_COLLECT_CONTENT = "上午：门诊%d人，线上%d人;";

    public static final String CONFIRM_FOLLOWUP_TIME_AFTERNOON_COLLECT_CONTENT = "下午：门诊%d人，线上%d人;";

    /**
     * 工单核销、取消，预约单
     */
    public static final String CURE_CHANGE_CANCEL = "预约单已取消";

    public static final String CURE_CHANGE_WRITE_OFF = "预约单已完成（已就诊）";

    public static final String CURE_BD_CONTENT = "%s%s，变更为自动完成";

    public static final String CURE_DA_CONTENT = "%s子工单，自动完成，触发条件为：%s";

    /**
     * 留痕模版
     */
    public static final String DEAL_BEFORE_NO_EFFECT = "%s %s 处理前失效";

    public static final String DEAL_AFTER_NO_EFFECT = "%s %s 处理后失效";

    public static final String AUTO_COMPLETE = "%s %s 自动完成";

    /**
     * 日志模版
     */
    public static final String SUB_DEAL_BEFORE_NO_EFFECT = "%s%s子工单，处理前失效，触发条件为:%s";

    public static final String SUB_DEAL_AFTER_NO_EFFECT = "%s%s子工单，处理后失效，触发条件为:%s";

    public static final String SUB_AUTO_COMPLETE = "%s%s子工单，自动完成，触发条件为:%s";

    public static final String WORK_ORDER_AUTO_COMPLETE = "工单自动完成，触发条件为:%s";

    public static final String WORK_ORDER_NO_EFFECT = "工单失效，触发条件为:%s";

    public static final String NO_EFFECT = "已失效";

    public static final String COMPLETE = "已自动完成";

    public static final String SUB_BD_AUTO_COMPLETE = "%s自动完成，触发条件为:%s";

    public static final String SUB_BD_AUTO_INVALID = "%s失效，触发条件为:%s";

    public static final String QUALITY_PROOF_LOG = "%s审核凭证%s为%s状态";

    public static final String QUICK_REMARK = "%s设置复诊为：%s，%S修改为%s";
}
