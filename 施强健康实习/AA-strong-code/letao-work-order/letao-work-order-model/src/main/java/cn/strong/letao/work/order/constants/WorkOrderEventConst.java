package cn.strong.letao.work.order.constants;

import java.io.Serializable;

/**
 * 工单事件名称常量类
 *
 * @author Mars
 * @date 2023/8/23 17:52
 */
public class WorkOrderEventConst implements Serializable {

    private WorkOrderEventConst() {}

    /**
     * 工单事件类型
     */
    public static final String SALE_CHANGE_EVENT = "saleChangeEvent";

    public static final String BUILD_RECORD_CREATE_EVENT = "buildRecordCreateEvent";

    public static final String DEAL_EVENT = "dealEvent";

    public static final String COMPLETE_EVENT = "completeEvent";

    public static final String OVERDUE_EVENT = "overdueEvent";

    public static final String OVERTIME_INVALID_EVENT = "overtimeInvalidEvent";

    public static final String FOLL_UP_COINCIDE_EVENT = "follUpCoincideEvent";

    public static final String FOLL_UP_CANCEL_EVENT = "follUpCancelEvent";

    public static final String FOLL_UP_COINCIDE_DISAPPEAR_EVENT = "follUpCoincideDisappearEvent";

    public static final String FOLLOWING_REPLY_EVENT = "followingReplyEvent";

    public static final String PRIVATE_MANY_TIMES_NO_REPLY_EVENT = "privateManyTimesNoReplyEvent";

    public static final String PRIVATE_NO_REPLY_EVENT = "privateNoReplyEvent";

    public static final String PRIVATE_REPLY_EVENT = "privateReplyEvent";

    public static final String HEALTH_DISTRIBUTE_EVENT = "healthDistributeEvent";

    public static final String TRANSFER_EVENT = "transferEvent";

    public static final String STATUS_CHANGE_EVENT = "statusChangeEvent";

    public static final String PRESCRIPTION_NOT_PAY_EVENT = "prescriptionNotPayEvent";

    public static final String PRESCRIPTION_CUSTOM_SERVICE_EVENT = "prescriptionCustomServiceEvent";

    public static final String PRESCRIPTION_BUY_EVENT = "prescriptionBuyEvent";

    public static final String PRESCRIPTION_INVALID_EVENT = "prescriptionInvalidEvent";

    public static final String BD_NOT_DEAL_NOT_PAY_EVENT = "bdNotDealNotPayEvent";

    public static final String ORDER_STATUS_CHANGE_EVENT = "orderStatusChangeEvent";

    public static final String REMINDER_INVALID_EVENT = "reminderInvalidEvent";

    public static final String REMINDER_INVALID_BATCH_EVENT = "reminderBatchInvalidEvent";

    public static final String ORDER_REGISTER_CREATE_EVENT = "orderRegisterCreateEvent";

    public static final String ORDER_REGISTER_INVALID_EVENT = "orderRegisterInvalidEvent";

    public static final String TO_BE_RECEIVED_CREATE_EVENT = "toBeReceivedCreateEvent";

    public static final String TO_BE_RECEIVED_INVALID_EVENT = "toBeReceivedInvalidEvent";

    public static final String REFUND_CREATE_EVENT = "refundCreateEvent";

    public static final String REFUND_INVALID_EVENT = "refundInvalidEvent";

    public static final String FOLLOW_UP_END_EVENT = "followUpEndEvent";

    public static final String UNABLE_DEAL_EVENT = "unableDealEvent";

    public static final String GUIDE_CONSULT_CREATE_EVENT = "guideConsultCreateEvent";

    public static final String FOLLOWING_PUSH_CREATE_EVENT = "followingPushCreateEvent";

    public static final String FOLLOWING_PUSH_COMPLETED_EVENT = "followingPushCompletedEvent";

    public static final String FOLLOWING_CREATE_EVENT = "followingCreateEvent";

    public static final String RENEWAL_APPLICATION_CREATE_EVENT = "renewalApplicationCreateEvent";

    public static final String RENEWAL_APPLICATION_COMPLETE_EVENT = "renewalApplicationCompleteEvent";

    public static final String SIGN_FOR_CREATE_EVENT = "signForCreateEvent";

    public static final String SIGN_FOR_ASSISTANT_CREATE_EVENT = "signForAssistantCreateEvent";

    public static final String SIGN_FOR_ASSISTANT_COMPLETE_EVENT = "signForAssistantCompleteEvent";

    public static final String SIGN_FOR_INVALID_EVENT = "signForInvalidEvent";

    public static final String FOLLOWUP_REMINDER_CREATE_EVENT = "followupReminderCreateEvent";

    public static final String OPEN_RESERVATION_CREATE_EVENT = "openReservationCreateEvent";

    public static final String TOMORROW_CLINIC_CREATE_EVENT = "tomorrowClinicCreateEvent";

    public static final String RESERVE_MEDICAL_RECORD_CREATE_EVENT = "reserveMedicalRecordCreateEvent";

    public static final String RESERVE_NOT_COMPLETED_CREATE_EVENT = "reserveNotCompletedCreateEvent";

    public static final String EFFECTIVENESS_CREATE_EVENT = "effectivenessCreateEvent";
    public static final String EFFECTIVENESS_INVALID_EVENT = "effectivenessInvalidEvent";
    public static final String EFFECTIVENESS_COMPLETE_EVENT = "effectivenessCompleteEvent";

    public static final String PENDING_WHOLE_PATIENT_SERVICE_CREATE_EVENT = "pendingWholePatientServiceCreateEvent";
    public static final String PENDING_WHOLE_PATIENT_SERVICE_INVALID_EVENT = "pendingWholePatientServiceInvalidEvent";

    public static final String DISTRIBUTE_SAVE_EVENT = "distributeSaveEvent";
    public static final String DISTRIBUTE_ROLLBACK_EVENT = "distributeRollbackEvent";

    public static final String DOING_AUTO_COMPLETE_EVENT = "doingAutoCompleteEvent";
    public static final String AUTO_COMPLETE_EVENT = "autoCompleteEvent";

    public static final String TRANSMIT_EVENT = "transmitEvent";

    public static final String FOLLOWUP_TRACK_CREATE_EVENT = "followupTrackCreateEvent";
    public static final String FOLLOWUP_TRACK_INVALID_EVENT = "followupTrackInvalidEvent";

    public static final String TO_ADD_FOLLOWUP_DATE_CREATE_EVENT = "toAddFollowupDateCreateEvent";
    public static final String TO_ADD_FOLLOWUP_DATE_INVALID_EVENT = "toAddFollowupDateInvalidEvent";

    public static final String FOLLOWUP_DATE_DISAGREE_CREATE_EVENT = "followupDateDisagreeCreateEvent";
    public static final String FOLLOWUP_DATE_DISAGREE_INVALID_EVENT = "followupDateDisagreeInvalidEvent";

    public static final String FOLLOWUP_DATE_UN_CONFIRM_CREATE_EVENT = "followupDateUnConfirmCreateEvent";
    public static final String FOLLOWUP_DATE_UN_CONFIRM_INVALID_EVENT = "followupDateUnConfirmInvalidEvent";

    public static final String SUPPLEMENT_MEDICAL_RECORD_CREATE_EVENT = "supplementMedicalRecordCreateEvent";
    public static final String SUPPLEMENT_MEDICAL_RECORD_INVALID_EVENT = "supplementMedicalRecordInvalidEvent";

    public static final String EFFECTIVE_SCAN_CODE_CREATE_EVENT = "effectiveScanCodeCreateEvent";
    public static final String EFFECTIVE_SCAN_CODE_INVALID_EVENT = "effectiveScanCodeInvalidEvent";

    public static final String DOCTOR_PRIVATE_CHAT_CREATE_EVENT = "doctorPrivateChatCreateEvent";
    public static final String DOCTOR_PRIVATE_CHAT_INVALID_EVENT = "doctorPrivateChatInvalidEvent";
    public static final String BD_ASSISTANT_CREATE_EVENT = "bdAssistantCreateEvent";
    public static final String EFFECTIVENESS_EVAL_CREATE_EVENT = "effectivenessEvalCreateEvent";
    public static final String EFFECTIVENESS_EVAL_INVALID_EVENT = "effectivenessEvalInvalidEvent";
    public static final String PRESCRIPTION_RECOM_DENIED_CREATE_EVENT = "prescriptionRecomDeniedCreateEvent";
    public static final String PRESCRIPTION_RECOM_DENIED_COMPLETE_EVENT = "prescriptionRecomDeniedCompleteEvent";
    public static final String EFFECTIVENESS_TRACK_CREATE_EVENT = "effectivenessTrackCreateEvent";
    public static final String BIZ_COMPLETE_EVENT = "bizCompleteEvent";
    public static final String BIZ_INVALID_EVENT = "bizInvalidEvent";
    public static final String BIZ_UPDATE_EVENT = "bizUpdateEvent";
    public static final String WAIT_RECEIVE_CREATE_EVENT = "waitReceiveCreateEvent";
    public static final String DOCTOR_REGISTER_ASSISTANT_EVENT = "doctorRegisterAssistantEvent";
    public static final String DOCTOR_REGISTER_BD_EVENT = "doctorRegisterBdEvent";
    public static final String BIZ_SUSPEND_EVENT = "bizSuspendEvent";

    public static final String BATCH_BIZ_SUSPEND_EVENT = "batchBizSuspendEvent";
    public static final String SUPPLEMENT_MEDICAL_RECORD_DA_CREATE_EVENT = "supplementMedicalRecordDaCreateEvent";
    public static final String NEW_FOLLOWUP_REMINDER_CREATE_EVENT = "newFollowupReminderCreateEvent";
    public static final String NEW_FOLLOWUP_REMINDER_INVALID_EVENT = "newFollowupReminderInvalidEvent";

    public static final String WORK_ORDER_PROCESS_CREATE_EVENT = "workOrderProcessCreateEvent";
    public static final String SUPPLEMENT_MEDICAL_RECORD_DA_BATCH_CREATE_EVENT = "supplementMedicalRecordDaBatchCreateEvent";
    public static final String DOCTOR_REGISTER_COMPLETE_EVENT="completeDoctorRegisterEvent";
    public static final String WORK_ORDER_PROCESS_CREATE_BATCH_EVENT = "workOrderProcessCreateBatchEvent";
    public static final String BIZ_EXPIRE_EVENT = "bizExpireEvent";
    public static final String CURE_RESERVE_CHANGE_EVENT = "cureReserveChangeEvent";
    public static final String CURE_RESERVE_CANCEL = "cureReserveCancel";
    public static final String CURE_RESERVE_WRITE_OFF = "cureReserveWriteOff";
    public static final String BIZ_INVALID_EVENT_V2 = "bizInvalidEventV2";
    public static final String ASSISTANT_CREATE_EVENT = "assistantCreateEvent";

    public static final String REMINDER_AUTO_BATCH_COMPLETE ="reminderAutoBatchCompleteEvent";
    public static final String AGREEMENT_APPROVAL_CREATE_EVENT ="agreementApprovalCreateEvent";
    public static final String AGREEMENT_DOCTOR_FAIL_CREATE_EVENT ="agreementDoctorFailCreateEvent";
    public static final String AGREEMENT_DELETE_EVENT ="agreementDeleteEvent";
    public static final String AGREEMENT_COMPLETE_EVENT ="agreementCompleteEvent";
    public static final String FOLLOWING_FEEDBACK_CREATE_EVENT ="followingFeedbackCreateEvent";
    public static final String REQUIREMENT_TRACKING_CREATE_EVENT ="requirementTrackingCreateEvent";
    public static final String HOSPITAL_FOLLOW_UP_CREATE_EVENT ="hospitalFollowUpCreateEvent";
    public static final String HOSPITAL_FOLLOW_UP_INVALID_EVENT = "hospitalFollowUpInvalidEvent";
    public static final String PRESCRIPTION_WAIT_PURCHASE_NUM_CREATE_EVENT ="prescriptionWaitPurchaseNumCreateEvent";
    public static final String PRESCRIPTION_WAIT_PURCHASE_NUM_INVALID_EVENT = "prescriptionWaitPurchaseNumInvalidEvent";

    public static final String PHONE_CONSULT_ASSISTANT_CREATE_EVENT = "phoneConsultAssistantEvent";

    public static final String PHONE_CONSULT_BD_CREATE_EVENT = "phoneConsultBdEvent";
    /**
     * 点对点工单事件
     */
    public static final String P2P_CREATE_OR_UPDATE_EVENT = "p2pCreateOrUpdateEvent";

    public static final String P2P_CONFIRM_EVENT = "p2pConfirmEvent";

    public static final String P2P_DENY_EVENT = "p2pDenyEvent";

    public static final String P2P_COMPLETE_EVENT = "p2pCompleteEvent";

    public static final String P2P_DELETE_EVENT = "p2pDeleteEvent";

    public static final String P2P_REVOKE_EVENT = "p2pRevokeEvent";

    public static final String P2P_OVERDUE_EVENT = "p2pOverdueEvent";
}
