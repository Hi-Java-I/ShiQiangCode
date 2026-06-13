package com.drstrong.health.assistant.constants;

public class WorkOrderEventConstant {

    public static final String PRESCRIPTION_NOT_PAY_EVENT = "prescriptionNotPayEvent";

    public static final String PRESCRIPTION_PAY_EVENT = "prescriptionBuyEvent";

    public static final String ORDER_STATUS_CHANGE_EVENT = "orderStatusChangeEvent";

    public static final String REMINDER_INVALID_EVENT = "reminderInvalidEvent";

    public static final String REMINDER_CREATE_EVENT = "reminderCreateEvent";

    public static final String REMINDER_CREATE_EVENT_TITLE = "复诊提醒工单";

    public static final String ORDER_REGISTER_CREATE_EVENT = "orderRegisterCreateEvent";

    public static final String ORDER_REGISTER_INVALID_EVENT = "orderRegisterInvalidEvent";

    public static final String TOBE_RECEIVED_INVALID_EVENT = "toBeReceivedInvalidEvent";

    public static final String TOBE_RECEIVED_CREATE_EVENT = "toBeReceivedCreateEvent";

    public static final String TOBE_RECEIVED_CREATE_EVENT_TITLE = "待接诊工单";

    public static final String REFUND_CREATE_EVENT = "refundCreateEvent";

    public static final String REFUND_INVALID_EVENT = "refundInvalidEvent";

    public static final String FOLLOWUP_END_EVENT = "followUpEndEvent";

    public static final String GUIDE_CONSULT_CREATE_EVENT = "guideConsultCreateEvent";

    public static final String BUILD_RECORD_CREAT_EVENT = "buildRecordCreateEvent";

    // 私聊未回复工单
    public static final String PRIVATE_NO_REPLY_CREAT_EVENT = "privateNoReplyEvent";

    public static final String PRIVATE_NO_REPLY_CREAT_EVENT_DA = "privateManyTimesNoReplyEvent";

    //疗效跟踪(待推送)创建事件
    public static final String FOLLOWING_PUSH_CREATE_EVENT = "followingPushCreateEvent";
    //疗效跟踪(待跟进)创建事件
    public static final String FOLLOWING_CREATE_EVENT = "followingCreateEvent";
    //疗效跟踪(待推送)工单 填写完成
    public static final String FOLLOWING_PUSH_COMPLETED_EVENT = "followingPushCompletedEvent";

    //续方待申请工单 创建事件
    public static final String REQUIRE_MEDICATION_CREATE_EVENT = "renewalApplicationCreateEvent";

    //健管续方工单创建事件（2024-07-30 全病程1.3新增）
    public static final String REQUIRE_MEDICATION_ASSISTANT_CREATE_EVENT = "renewalApplicationAssistantCreateEvent";

    // （旧）签收工单创建事件
    public static final String SIGN_FOR_CREATE_EVENT = "signForCreateEvent";

    // （新）签收工单（复诊预约二期）创建事件
    public static final String SIGN_FOR_FOLLOWUP_CREATE_EVENT = "signForFollowupCreateEvent";
    // 健管签收工单创建事件（2024-07-30 全病程1.3新增）
    public static final String SIGN_FOR_ASSISTANT_CREATE_EVENT = "signForAssistantCreateEvent";
    public static final String SIGN_FOR_FOLLOWUP_CREATE_EVENT_PROCESS_TITLE = "患者药品物流已签收，待确认并告知服药，推送工单";

    //public static final String SIGN_FOR_FOLLOWUP_CREATE_EVENT_WORK_ORDER_TAST ="%s患者%s药品物流已签收，待确认并告知服药";
    public static final String SIGN_FOR_FOLLOWUP_CREATE_EVENT_WORK_ORDER_TAST = "患者已进行药品签收，请进行关怀";
    // 签收工单失效事件
    public static final String SIGN_FOR_INVALID_EVENT = "signForInvalidEvent";
    // 签收工单完成事件
    public static final String SIGN_FOR_ASSISTANT_COMPLETE_EVENT = "signForAssistantCompleteEvent";

    // 开通预约工单创建事件
    public static final String OPEN_RESERVATION_CREATE_EVENT = "openReservationCreateEvent";

    //public static final String OPEN_RESERVATION_CREATE_EVENT_PROCESS_TITLE =" %s医生已审核通过，未设置线下出诊时间，推送工单";
    public static final String OPEN_RESERVATION_CREATE_EVENT_PROCESS_TITLE = "%s医生已审核通过,未设置线下出诊时间,请及时与医生沟通,帮医生设置";

    public static final String OPEN_RESERVATION_CREATE_EVENT_WORK_ORDER_TAST = "%s医生已审核通过，未设置线下出诊时间，请及时与医生沟通，帮医生设置";

    // 明日就诊工单创建事件
    public static final String TOMORROW_CLINIC_CREATE_EVENT = "tomorrowClinicCreateEvent";

    public static final String TOMORROW_CLINIC_CREATE_EVENT_PROCESS_TITLE = " 明日有%d位患者复诊预约，推送工单";

    public static final String TOMORROW_CLINIC_CREATE_EVENT_WORK_ORDER_TAST = "明日有%d位患者复诊预约就诊提醒";

    // 预约病历工单创建事件
    public static final String RESERVE_MEDICAL_RECORD_CREATE_EVENT = "reserveMedicalRecordCreateEvent";

    public static final String RESERVE_MEDICAL_RECORD_CREATE_EVENT_PROCESS_TITLE = "%s患者复诊预约已就诊需上传病历，推送工单";

    public static final String RESERVE_MEDICAL_RECORD_CREATE_EVENT_WORK_ORDER_TAST = "%s患者复诊预约已就诊需上传病历";

    // 预约未就诊工单创建事件
    public static final String RESERVE_NOT_COMPLETED_CREATE_EVENT = "reserveNotCompletedCreateEvent";

    public static final String RESERVE_NOT_COMPLETED_CREATE_EVENT_PROCESS_TITLE = "%s患者复诊预约未就诊，推送工单";

    public static final String RESERVE_NOT_COMPLETED_CREATE_EVENT_WORK_ORDER_TAST = "%s(患者)复诊预约未就诊，请尽快确认";

    public static final String TOBE_RECEIVED_CREATE_BD_EVENT = "toBeReceivedForBdCreateEvent";
    public static final String TOBE_RECEIVED_CREATE_BD_EVENT_PROCESS_TITLE = "患者发起问诊15分钟未处理,生成BD工单";

    // 业务完成事件
    public static final String BIZ_COMPLETE_EVENT = "bizCompleteEvent";

    // bd协助工单
    public static final String BD_ASSISTANT_CREATE_EVENT = "bdAssistantCreateEvent";
    // 复诊日期-不同意工单事件
    public static final String FOLLOWUP_DATE_DISAGREE_CREATE_EVENT = "followupDateDisagreeCreateEvent";
    public static final String FOLLOWUP_DATE_DISAGREE_INVALID_EVENT = "followupDateDisagreeInvalidEvent";
    public static final String FOLLOWUP_DATE_DISAGREE_CREATE_EVENT_WORK_ORDER_TASK = "%s不同意复诊日期/方式，请多方沟通确认";

    // 复诊日期-未确认工单事件
    public static final String FOLLOWUP_DATE_UNCONFIRM_CREATE_EVENT = "followupDateUnConfirmCreateEvent";
    public static final String FOLLOWUP_DATE_UNCONFIRM_INVALID_EVENT = "followupDateUnConfirmInvalidEvent";
    public static final String FOLLOWUP_DATE_UNCONFIRM_CREATE_EVENT_WORK_ORDER_TASK = "待%s确认复诊日期和方式";

    //医生私聊工单
    public static final String DOCTOR_NO_REPLY_EVENT = "doctorPrivateChatCreateEvent";
    //医生私聊自动完成工单
    public static final String DOCTOR_INVALID_NO_REPLY_EVENT = "doctorPrivateChatInvalidEvent";
    // 有效扫码工单事件
    public static final String EFFECTIVE_SCAN_CODE_CREATE_EVENT = "effectiveScanCodeCreateEvent";
    public static final String EFFECTIVE_SCAN_CODE_INVALID_EVENT = "effectiveScanCodeInvalidEvent";
    public static final String EFFECTIVE_SCAN_CODE_CREATE_EVENT_WORK_ORDER_TASK = "%s%s%s触发复诊行为，但未核销复诊预约单，请确认是否复诊";

    // 补充诊疗记录工单事件
    public static final String SUPPLEMENT_MEDICAL_RECORD_CREATE_EVENT = "supplementMedicalRecordCreateEvent";
    public static final String SUPPLEMENT_MEDICAL_RECORD_DA_CREATE_EVENT = "supplementMedicalRecordDaCreateEvent";
    public static final String SUPPLEMENT_MEDICAL_RECORD_INVALID_EVENT = "supplementMedicalRecordInvalidEvent";

    public static final String SUPPLEMENT_MEDICAL_RECORD_CREATE_EVENT_PROCESS_TITLE = "患者扫码后未及时上传诊疗记录，已过3小时，生成BD工单请协助补充";

    public static final String SUPPLEMENT_MEDICAL_RECORD_CREATE_EVENT_WORK_ORDER_TASK = "%s患者仍未补充诊疗记录，请协助补充";

    // 复诊跟踪工单事件
    public static final String FOLLOWUP_TRACK_CREATE_EVENT = "followupTrackCreateEvent";
    public static final String FOLLOWUP_TRACK_INVALID_EVENT = "followupTrackInvalidEvent";
    public static final String FOLLOWUP_TRACK_CREATE_EVENT_WORK_ORDER_TASK = "%s患者复诊日期已过未复诊，请跟踪患者复诊情况";

    // 疗效判定工单创建事件
    public static final String EFFECTIVENESS_EVAL_CREATE_EVENT = "effectivenessEvalCreateEvent";

    public static final String EFFECTIVENESS_EVAL_CREATE_EVENT_WORK_ORDER_TASK = "系统判定%s患者疗效为无效，请人工跟进是否有效";

    // 待添加复诊日期工单事件
    public static final String TO_ADD_FOLLOWUP_DATE_CREATE_EVENT = "toAddFollowupDateCreateEvent";
    public static final String TO_ADD_FOLLOWUP_DATE_INVALID_EVENT = "toAddFollowupDateInvalidEvent";
    public static final String TO_ADD_FOLLOWUP_DATE_CREATE_EVENT_WORK_ORDER_TASK = "%s-%s添加诊疗记录，请协助添加复诊日期";

    // 新疗效跟踪工单事件
    public static final String EFFECTIVENESS_TRACK_CREATE_EVENT = "effectivenessTrackCreateEvent";

    // 疗效反馈工单创建事件
    public static final String FOLLOWING_FEEDBACK_CREATE_EVENT = "followingFeedbackCreateEvent";

    // 疗效判定工单失效事件
    public static final String EFFECTIVENESS_EVAL_INVALID_EVENT = "effectivenessEvalInvalidEvent";

    //医生未接诊工单事件
    public static final String DOCTOR_NO_REPLAY_CREATE_EVENT = "waitReceiveCreateEvent";
    public static final String DOCTOR_NO_REPLAY_CREATE_EVENT_WORK_ORDER_TASK = "%s患者发起问诊，请先协助医生预问诊";

    // 处方代购
    public static final String ORDER_STATUS_CHANGE_CANCEL_EVENT_PROCESS_TITLE = "处方作废，BD工单失效";
    public static final String ORDER_STATUS_CHANGE_INVALID_EVENT_PROCESS_TITLE = "处方失效，BD工单失效";

    // 过期事件
    public static final String BIZ_EXPIRE_EVENT = "bizExpireEvent";

    //预约单状态变更事件
    public static final String CURE_RESERVE_CHANGE_EVENT = "cureReserveChangeEvent";
    //推荐处方审核未通过事件
    public static final String PRESCRIPTION_RECOM_DENIED_CREATE_EVENT = "prescriptionRecomDeniedCreateEvent";
    public static final String PRESCRIPTION_RECOM_DENIED_COMPLETE_EVENT = "prescriptionRecomDeniedCompleteEvent";

    //医生注册工单事件
    public static final String DOCTOR_REGISTER_ASSISTANT_EVENT = "doctorRegisterAssistantCreateEvent";
    public static final String DOCTOR_REGISTER_BD_EVENT = "doctorRegisterBdCreateEvent";
    public static final String DOCTOR_REGISTER_COMPLETE = "completeRegisterEvent";


    //患者私聊健管工单创建事件
    public static final String PATIENT_CHET_WORK_ORDER_CREATE_EVENT = "patientChetWorkOrderCreateEvent";

    //协定方待审核BD工单创建事件
    public static final String AGREEMENT_APPROVAL_CREATE_EVENT = "agreementApprovalCreateEvent";
    public static final String AGREEMENT_APPROVAL_CREATE_EVENT_WORK_TASK = "%s医生的协定方《%s》待审核，请尽快处理！";
    public static final String AGREEMENT_APPROVAL_CREATE_EVENT_PROCESS_TITLE = "新建协定方待省总审核，生成BD工单";

    //协定方医生审核不通过BD工单创建事件
    public static final String AGREEMENT_DOCTOR_FAIL_CREATE_EVENT = "agreementDoctorFailCreateEvent";
    public static final String AGREEMENT_DOCTOR_FAIL_CREATE_EVENT_WORK_TASK = "%s医生的协定方《%s》医生审核未通过，请尽快处理！";
    public static final String AGREEMENT_DOCTOR_FAIL_CREATE_EVENT_PROCESS_TITLE = "新建协定方医生审核不通过，生成BD工单";
    public static final String AGREEMENT_APPROVAL_INVALID_EVENT = "agreementDeleteEvent";
    public static final String AGREEMENT_APPROVAL_COMPLETE_EVENT = "agreementCompleteEvent";

    //需求跟踪工单工单任务文案
    public static final String REQUIRE_FOLLOW_WORK_ORDER_TASK="%s患者给你发送了一条消息，请进行服务";

    //随访任务工单
    public static final String HOSPITAL_FOLLOW_UP_CREATE_EVENT ="hospitalFollowUpCreateEvent";
    public static final String HOSPITAL_FOLLOW_UP_WORKER_ORDER_TASK ="请为患者进行第%s阶段的随访";
    public static final String HOSPITAL_FOLLOW_UP_INVALID_EVENT = "hospitalFollowupPlanInvalidEvent";
    public static final String HOSPITAL_FOLLOW_UP_INVALID_REASON = "售后失效随访任务";

    //健管处方待购工单
    public static final String PRESCRIPTION_CUSTOM_SERVICE_EVENT = "prescriptionCustomServiceEvent";
    public static final String PRESCRIPTION_CUSTOM_SERVICE_PROCESS_TITLE = "【%s】医生向【%s】患者开具了一个处方，智能医助已服务且患者发起人工服务";


    //处方待购数工单
    public static final String PRESCRIPTION_WAIT_PURCHASE_NUM_CREATE_EVENT = "prescriptionWaitPurchaseNumCreateEvent";
    public static final String PRESCRIPTION_WAIT_PURCHASE_NUM_INVALID_EVENT = "prescriptionWaitPurchaseNumInvalidEvent";

    //电话视频咨询待确认
    public static final String  PHONE_CONSULT_CREATE_BD_EVENT = "phoneConsultBdEvent";
    public static final String PHONE_CONSULT_CREATE_DA_EVENT = "phoneConsultAssistantEvent";
    public static final String PHONE_CONSULT_COMPLETE_EVENT = "phoneConsultCompleteEvent";

    public static final String PHONE_CONSULTATION_PENDING_CONFIRMATION_TITLE = "电话咨询待确认";
    public static final String VIDEO_CONSULTATION_PENDING_CONFIRMATION_TITLE = "视频咨询待确认";


}
