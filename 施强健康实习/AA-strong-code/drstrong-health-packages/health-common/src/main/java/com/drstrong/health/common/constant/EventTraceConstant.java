package com.drstrong.health.common.constant;

/**
 * 埋点相关的常量
 */
public class EventTraceConstant {

    /**
     * 处方类型
     */
    public static final String BUSINESS_TYPE_RECOMMEND = "recommend";
    public static final String BUSINESS_TYPE_HEALTH_PRESCRIPTION = "healthPrescription";

    /**
     * 处方埋点：开方 下单  退款
     */
    public static final String RECOMMEND_TRACE_TYPE_NEW = "prescriptionDoctorNew";
    public static final String RECOMMEND_TRACE_TYPE_ORDER_BUY = "prescriptionPatientBuy";
    public static final String RECOMMEND_TRACE_TYPE_ORDER_CREAT = "prescriptionPatientCreatOrder";
    public static final String RECOMMEND_TRACE_TYPE_POSTSALE_REFUND = "prescriptionPatientRefund";
    public static final String RECOMMEND_TRACE_TYPE_INVALID = "prescriptionDoctorInvalid";
    public static final String RECOMMEND_TRACE_TYPE_NEW_PROCESS = "prescriptionDoctorNewProcess";
    public static final String RECOMMEND_TRACE_TYPE_ORDER_BUY_PROCESS = "prescriptionPatientBuyProcess";
    public static final String RECOMMEND_TRACE_TYPE_INVALID_PROCESS = "prescriptionDoctorInvalidProcess";

    public static final String RECOMMEND_TRACE_REASON_NEW_RECOMMEND = "医生开处方";
    public static final String RECOMMEND_TRACE_REASON_NEW_HEALTH = "医生开健康辅助方";
    public static final String RECOMMEND_TRACE_REASON_CREAT_ORDER_RECOMMEND = "患者下单创建处方订单";
    public static final String RECOMMEND_TRACE_REASON_CREAT_ORDER_HEALTH = "患者下单创建健康辅助方订单";
    public static final String RECOMMEND_TRACE_REASON_PURCHASE_RECOMMEND = "患者购买处方";
    public static final String RECOMMEND_TRACE_REASON_PURCHASE_HEALTH = "患者购买健康辅助方";
    public static final String RECOMMEND_TRACE_REASON_REFUND_RECOMMEND = "患者申请处方退款";
    public static final String RECOMMEND_TRACE_REASON_REFUND_HEALTH = "患者申请健康辅助方退款";
    public static final String RECOMMEND_TRACE_REASON_PRESCRIPTION_ACTION = "医生开方行为记录";
    public static final String RECOMMEND_TRACE_REASON_INVALID_RECOMMEND = "医生作废处方行为记录";
    public static final String RECOMMEND_TRACE_REASON_INVALID_HEALTH = "医生作废健康辅助方行为记录";
    public static final String RECOMMEND_TRACE_REASON_NEW_RECOMMEND_PROCESS = "工单配置化-医生开处方";
    public static final String RECOMMEND_TRACE_REASON_PATIENT_BUY_PROCESS = "工单配置化-患者购买操作";
    public static final String RECOMMEND_TRACE_REASON_INVALID_RECOMMEND_PROCESS = "工单配置化-医生作废处方行为记录";

    /**
     * 复诊预约单
     */
    public static final String BUSINESS_TYPE_CURE_RESERVE = "cureReserve";

    /**
     * 复诊行为埋点  场景枚举参考 ReserveEntryEnum
     */
    public static final String CURE_RESERVE_TRACE_TYPE_ACTION_RECORD = "cureReserveActionRecord";
    public static final String CURE_RESERVE_TRACE_TYPE_REASON_ACTION_ADD = "复诊预约单-创建";
    public static final String CURE_RESERVE_TRACE_TYPE_REASON_ACTION_UPDATE = "复诊预约单-更新";

    /**
     * 复诊预约  修改复诊预约
     */
    public static final String CURE_RESERVE_TRACE_TYPE_MODIFY = "cureReserveModify";
    public static final String CURE_RESERVE_TRACE_REASON_MODIFY = "修改复诊日期";

    /**
     * 复诊提醒工单处理痕迹
     */
    public static final String WORK_ORDER_PROCESS_TRACE = "workOrderProcessTrace";

    /**
     * 复诊提醒工单质检
     */
    public static final String WORK_ORDER_QUALITY_INSPECTION = "workOrderQualityInspection";
    public static final String WORK_ORDER_QUALITY_INSPECTION_REASON = "复诊提醒工单质检";

    /**
     * 子工单埋点事件
     */
    public static final String SUB_WORK_ORDER_TRACE = "subWorkOrderTrace";
    /**
     * 患者导诊埋点事件
     */
    public static final String PATIENT_GUIDE_TRACE = "patientGuideTrace";
    /**
     * 问诊发起，拒绝，接受埋点事件
     */
    public static final String CONSULT_TRACE_TYPE_ACCEPT = "consultAccept";
    public static final String CONSULT_TRACE_REASON_ACCEPT = "接受问诊";
    public static final String CONSULT_TRACE_TYPE_START = "consultStart";
    public static final String CONSULT_TRACE_REASON_START = "发起问诊";
    public static final String CONSULT_TRACE_TYPE_REJECT = "consultReject";
    public static final String CONSULT_TRACE_REASON_REJECT = "拒绝问诊";
    public static final String BUSINESS_TYPE_CONSULT = "consult";
    public static final String CONSULT_TRACE_TYPE_START_PROCESS = "consultStartProcess";
    public static final String CONSULT_TRACE_REASON_START_PROCESS = "工单配置化-发起问诊";
    public static final String CONSULT_TRACE_TYPE_ACCEPT_PROCESS = "consultAcceptProcess";
    public static final String CONSULT_TRACE_REASON_ACCEPT_PROCESS = "工单配置化-接受问诊";
    public static final String CONSULT_TRACE_TYPE_REJECT_PROCESS = "consultRejectProcess";
    public static final String CONSULT_TRACE_REASON_REJECT_PROCESS = "工单配置化-拒绝问诊";

    /**
     * 需求跟踪埋点事件
     */
    public static final String REQUIRE_FOLLOW_TRACE = "requireFollowTrace";
    public static final String REQUIRE_FOLLOW_TRACE_REASON = "需求跟踪埋点事件";
    /**
     * 患者私聊埋点事件
     */
    public static final String PRIVATE_CHAT_TRACE = "privateChatTrace";
    public static final String PRIVATE_CHAT_TRACE_REASON = "患者私聊埋点事件";
    /**
     * 绑定医生埋点事件
     */
    public static final String BIND_DOCTOR_TRACE = "bindDoctor";
    public static final String BIND_DOCTOR_TRACE_REASON = "绑定医生埋点事件";
    /**
     * bd医生私聊群私聊埋点事件
     */
    public static final String BD_DOCTOR_PRIVATE_CHAT_TRACE = "bdDoctorPrivateChatTrace";
    public static final String BD_DOCTOR_PRIVATE_CHAT_TRACE_REASON = "bd医生私聊群私聊埋点事件";
    /**
     * bd完成待接诊工单埋点
     */
    public static final String BD_COMPLETE_WAIT_RECEIVE_WORK_ORDER_TRACE = "bdCompleteWaitReceiveWorkOrderTrace";
    public static final String BD_COMPLETE_WAIT_RECEIVE_WORK_ORDER_TRACE_REASON = "bd完成待接诊工单埋点事件";


    /**
     * 心身临观项目埋点
     */
    public static final String MIND_BODY_SIGN_MEDICATION_PLAN = "mindBodySignMedicationPlan";
    public static final String MIND_BODY_SIGN_MEDICATION_PLAN_TRACE_REASON = "签收生成用药计划";
    public static final String MIND_BODY_RECOMMEND_TRACE_TYPE_ORDER_BUY = "mindBodyRecommendPatientBuy";
    public static final String MIND_BODY_RECOMMEND_TRACE_REASON_PURCHASE_RECOMMEND = "患者购买药品";
    public static final String MIND_BODY_SUPPLEMENT_MEDICAL = "mindBodySupplementMedical";
    public static final String MIND_BODY_SUPPLEMENT_MEDICAL_TRACE_REASON = "补充诊疗记录";
    public static final String MIND_BODY_PATIENT_JOIN_GROUP_EVENT = "mindBodySignPatientJoinGroup";
    public static final String MIND_BODY_PATIENT_JOIN_GROUP_TYPE = "mindBodyPatientJoinGroup";
    public static final String MIND_BODY_PATIENT_SEND_SCALE_EVENT = "mindBodySignPatientSendScale";
    public static final String MIND_BODY_PATIENT_SEND_SCALE_TYPE = "mindBodyPatientSendScale";
    public static final String MIND_BODY_PATIENT_SAVE_SEND_SCALE_EVENT = "mindBodySignPatientSaveScaleSendRecord";
    public static final String MIND_BODY_PATIENT_SAVE_SEND_SCALE_TYPE = "mindBodyPatientSaveSendScaleRecord";

    /**
     * 临观项目更年期埋点
     */
    public static final String CLIMACTERIC_ACCEPT_CONSULT = "climactericAcceptConsult";
    public static final String CLIMACTERIC_ACCEPT_CONSULT_TRACE_REASON = "接受问诊埋点";
    public static final String CLIMACTERIC_BIND_DOCTOR = "climactericBindDoctor";
    public static final String CLIMACTERIC_BIND_DOCTOR_TRACE_REASON = "绑定医生";

    /**
     * 合作医院获取每日随访任务工单埋点
     */
    public static final String HOSPITAL_FOLLOWUP_WORK_ORDER_TRACE = "hospitalFollowupWorkOrder";
    public static final String HOSPITAL_FOLLOWUP_WORK_ORDER_TRACE_REASON = "合作医院每日随访任务工单";

    /**
     * 职业女性触达项目埋点
     */
    public static final String ACTIVITY_PROJECT_WOMEN_OPEN_IM_MSG = "activityProjectWomenOpenImMsg";
    public static final String ACTIVITY_PROJECT_WOMEN_OPEN_IM_MSG_REASON = "职业女性触达打开短信链接";
    public static final String ACTIVITY_PROJECT_WOMEN_READ_POPULAR_SCIENCE = "activityProjectWomenReadPop";
    public static final String ACTIVITY_PROJECT_WOMEN_READ_POPULAR_SCIENCE_REASON = "职业女性触达查看科普";

    /**
     * 患者工作台项目——患者待办埋点
     */
    public static final String PATIENT_BACKLOG_TRACE = "patientBacklogTrace";
    public static final String PATIENT_BACKLOG_TRACE_REASON = "患者待办埋点";

    /**
     * 量表测评点击进入场景埋点
     */
    public static final String SCALE_CENTER_CLICK_SCENE_INTRODUCTION = "scaleCenterClickSceneIntroduction";
    public static final String SCALE_CENTER_CLICK_SCENE_INTRODUCTION_REASON = "量表测评点击进入介绍页";
    public static final String SCALE_CENTER_CLICK_SCENE_DETAIL = "scaleCenterClickSceneDetail";
    public static final String SCALE_CENTER_CLICK_SCENE_DETAIL_REASON = "量表测评点击进入详情页";

    /**
     * 及时工单埋点
     */
    public static final String TIMELY_WORK_ORDER_TRACE = "timelyWorkOrderTrace";
    public static final String TIMELY_WORK_ORDER_TRACE_REASON = "及时工单分配转交埋点事件";


    /**
     * 状态变更
     */
    public static final String CONSULT_STATUS_CHANGE = "consultStatusChange";
    public static final String CONSULT_STATUS_CHANGE_REASON = "问诊状态变更";

    /**
     * 确认问诊预约
     */
    public static final String CONFIRM_CONSULT_RESERVATION = "confirmConsultReservation";
    public static final String CONFIRM_CONSULT_RESERVATION_REASON = "确认问诊咨询";
}
