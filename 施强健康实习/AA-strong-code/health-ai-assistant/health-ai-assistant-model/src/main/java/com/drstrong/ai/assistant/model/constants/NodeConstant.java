package com.drstrong.ai.assistant.model.constants;

/**
 * node节点静态常量
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 19:06 2025/7/3
 * @description ：node节点静态常量
 */
public class NodeConstant {
    public static final String QUESTION_FORECAST_NODE = "questionForecastNode";
    public static final String AFTER_SALE_NODE = "afterSaleNode";
    public static final String MEDICINE_CONSULT_NODE = "medicineConsultNode";
    public static final String QUESTION_REWRITE_NODE = "questionRewriteNode";
    public static final String SHOPPING_GUIDE_NODE = "shoppingGuideNode";
    public static final String CUSTOMER_SERVICE_NODE = "customerServiceNode";
    public static final String ANSWER_PROTECT_NODE = "answerProtectNode";
    public static final String ANSWER_PROTECT_JUDGE_NODE = "answerProtectJudgeNode";
    public static final String TRIGGER_PRESCRIPTION_SERVICE_NODE = "triggerPrescriptionServiceNode";
    public static final String LLM_JUSTICE_NODE = "llmJusticeNode";
    public static final String CHAT_NODE = "chatNode";
    public static final String PRESCRIPTION_PAY_INTENTION_NODE = "prescriptionPayIntentionNode";
    public static final String PRESCRIPTION_UN_PAY_INTENTION_NODE = "prescriptionUnPayIntentionNode";
    public static final String QUERY_PATIENT_NODE = "queryPatientNode";
    public static final String QUERY_PRESCRIPTION_NODE = "queryPrescriptionNode";
    public static final String QUESTION_JUDGE_NODE = "questionJudgeNode";
    public static final String RAG_CHUNKS_NODE = "ragChunksNode";
    public static final String RAG_JUDGE_NODE = "ragJudgeNode";
    public static final String BASELINE_REPLY_NODE = "BaselineReply";
    public static final String OCR_NODE = "ocrNode";
    public static final String REMARK_INTENTION_NODE = "remarkIntentionNode";
    public static final String QUERY_REMARK_INFO_NODE = "queryRemarkInfoNode";
    public static final String QUERY_ENABLE_OR_IN_PROGRESS_AI_SCENE_NODE = "queryEnableOrInProgressAiSceneNode";
    public static final String QUERY_AI_SCENE_DESCRIPTION_NODE = "queryAiSceneDescriptionNode";
    public static final String BUSINESS_WORKFLOW_PROCESSING_NODE = "businessWorkflowProcessingNode";
    public static final String ENABLE_SCENE_DECISION_JUDGE_NODE = "enableSceneDecisionJudgeNode";
    public static final String UNCONFIRMED_QUESTION_JUDGE_NODE = "unconfirmedQuestionJudgeNode";
    public static final String UNCONFIRMED_QUESTION_FORECAST_NODE = "unconfirmedQuestionForecastNode";
    public static final String UNCONFIRMED_CUSTOMER_SERVICE_NODE = "unconfirmedCustomerServiceNode";
    public static final String UNCONFIRMED_RAG_JUDGE_NODE = "unconfirmedRagJudgeNode";
    public static final String UNCONFIRMED_INTENTION_JUDGE_NODE = "unconfirmedIntentionJudgeNode";
    public static final String UNCONFIRMED_NO_FOLLOW_UP_NEEDED_JUDGE_NODE = "unconfirmedNoFollowUpNeededJudgeNode";
    public static final String GUIDE_FOLLOW_UP_DATE_CONFIRMATION_JUDGE_NODE = "guideFollowUpDateConfirmationJudgeNode";
    public static final String UNCONFIRMED_RAG_CHUNKS_NODE = "unconfirmedRagChunksNode";
    public static final String UNCONFIRMED_QUESTION_REWRITE_NODE = "unconfirmedQuestionRewriteNode";
    public static final String FOLLOW_UP_RAG_CHUNKS_NODE = "followUpRagChunksNode";
    /**
     * 私聊节点
     */
    public static final String PATIENT_PRIVATE_DOCTOR_QUESTION_NODE = "patientPrivateDoctorQuestionNode";
    public static final String PATIENT_PRIVATE_SUPPLEMENT_MEDICAL_NODE = "patientPrivateSupplementMedicalNode";
    public static final String PATIENT_PRIVATE_QUESTION_NODE = "patientPrivateQuestionNode";
    public static final String PATIENT_PRIVATE_RAG_NODE = "patientPrivateRagNode";
    public static final String PATIENT_PRIVATE_RAG_REWRITE_NODE = "patientPrivateRagRewriteNode";
    public static final String PATIENT_PRIVATE_RAG_CHUNKS_NODE = "patientPrivateRagChunksNode";
    public static final String PATIENT_PRIVATE_INTENT_RECOGNITION_NODE = "patientPrivateIntentRecognitionNode";
    public static final String PATIENT_PRIVATE_TRANSFORM_TREATMENT_RECORD_NODE = "patientPrivateTransformTreatmentRecordNode";
    public static final String PATIENT_PRIVATE_MODIFY_DATE_NODE = "patientPrivateModifyDateNode";

    public static final String PATIENT_PRIVATE_QUESTION_FORECAST_NODE = "patientPrivateQuestionForecastNode";
    public static final String PATIENT_PRIVATE_CONSULTATION_NODE = "patientPrivateConsultationNode";
    public static final String PATIENT_PRIVATE_CUSTOMER_SERVICE_NODE = "patientPrivateCustomerServiceNode";
    public static final String PATIENT_PRIVATE_CONTINUED_PRESCRIPTION_NODE = "patientPrivateContinuedPrescriptionNode";
    public static final String PATIENT_PRIVATE_COMPLETE_FOLLOW_UP_NODE="patientPrivateCompleteFollowUpNode";
    /**
     * 复诊提醒节点
     */
    public static final String REMINDER_CUSTOMER_SERVICE_NODE = "ReminderCustomerServiceNode";
    public static final String REMINDER_MEDICINE_NODE = "ReminderMedicineNode";

    public static final String REMINDER_RAG_JUDGE_NODE="ReminderRagJudgeNode";
    public static final String REMINDER_RAG_CHUNKS_NODE="ReminderRagChunksNode";
    public static final String REMINDER_QUESTION_REWRITE_NODE = "ReminderQuestionRewriteNode";
    public static final String REMINDER_SUMMARY_NODE = "reminderSummaryNode";

    public static final String REMINDER_CONTINUED_PRESCRIPTION_NODE = "ReminderContinuedPrescriptionNode";
    public static final String REMINDER_SUMMARY_CONSULTATION_NODE = "ReminderSummaryConsultationNode";
    public static final String TRACK_FOLLOW_UP_NODE="trackFollowUpNode";
    //引导疗效
    public static final String REMINDER_GUIDE_EFFICACY_NODE="reminderGuideEfficacyNode";
    //引导复诊
    public static final String REMINDER_GUIDE_FOLLOW_UP_NODE="reminderGuideFollowUpNode";
    //已经复诊
    public static final String REMINDER_COMPLETE_FOLLOW_UP_NODE="reminderCompleteFollowUpNode";
    //修改复诊日期
    public static final String REMINDER_MODIFIED_DATE_NODE="reminderModifiedDateNode";

    //问题预测
    public static final String REMINDER_QUESTION_FORECAST_NODE = "ReminderQuestionForecastNode";
    //是否疗效相关 /是/否
    public static final String REMINDER_EFFICACY_JUDGE_NODE = "ReminderEfficacyJudgeNode";
    public static final String REMINDER_REQUIRE_PRESCRIPTION_NODE = "ReminderRequirePrescriptionNode";
    //是否无关话题 /专业/未定义
    public static final String REMINDER_QUESTION_JUDGE_NODE  = "ReminderQuestionJudgeNode";
    //是否明确疗效 /不明确/好/坏
    public static final String REMINDER_CLEAR_EFFICACY_JUDGE_NODE = "ReminderClearEfficacyJudeNode";
    //是否是规则内药物 /是/否
    public static final String REMINDER_RULES_MEDICINE_JUDGE_NODE = "ReminderRulesMedicineJudgeNode";
    //复诊意向 能复诊/已复诊/不能按时复诊
    public static final String REMINDER_WISH_JUDGE_NODE = "ReminderWishJudgeNode";
    // 复诊提醒主动触达工作流节点
    public static final String TRIGGER_FOLLOW_UP_REMINDER_GRAPH_SERVICE_NODE = "triggerFollowUpReminderGraphServiceNode";
    // 复诊跟踪主动触达工作流节点
    public static final String TRIGGER_FOLLOW_UP_TRACKING_SERVICE_NODE = "triggerFollowUpTrackingServiceNode";
    //复诊未确认主动触发工作流节点
    public static final String TRIGGER_UNCONFIRMED_DATE_ACTIVE_GRAPH_SERVICE_NODE = "triggerUnconfirmedDateActiveGraphServiceNode";
    public static final String REMINDER_NO_LONGER_FOLLOW_UP_NODE = "reminderNoLongerFollowUpNode";
    public static final String REMINDER_RECOGNIZE_NO_LONGER_FOLLOW_UP_NODE = "reminderRecognizeNoLongerFollowUpNode";

    /**
     * 填写诊断及复诊日期节点
     */
    // 填写诊断及复诊日期主动触达工作流节点
    public static final String TRIGGER_SUPPLEMENT_GRAPH_SERVICE_NODE = "triggerSupplementGraphServiceNode";
    // 转人工
    public static final String SUPPLEMENT_CUSTOMER_SERVICE_NODE = "SupplementCustomerServiceNode";
    // 无关话题
    public static final String SUPPLEMENT_QUESTION_JUDGE_NODE  = "SupplementQuestionJudgeNode";
    // 问题预测
    public static final String SUPPLEMENT_QUESTION_FORECAST_NODE = "SupplementQuestionForecastNode";
    // 患者问诊、补充诊疗、续方
    public static final String SUPPLEMENT_PATIENT_INTENT_NODE = "SupplementPatientIntentNode";
    // RAG相关
    public static final String SUPPLEMENT_RAG_JUDGE_NODE="SupplementRagJudgeNode";
    public static final String SUPPLEMENT_RAG_CHUNKS_NODE="SupplementRagChunksNode";
    public static final String SUPPLEMENT_QUESTION_REWRITE_NODE = "SupplementQuestionRewriteNode";
    // 问诊节点
    public static final String SUPPLEMENT_CONSULT_NODE = "SupplementConsultNode";
    // 补充诊疗节点
    public static final String SUPPLEMENT_ACTION_NODE = "SupplementActionNode";
    // 续方节点
    public static final String SUPPLEMENT_PRESCRIPTION_NODE = "SupplementPrescriptionNode";
    // 新老患者识别节点
    public static final String SUPPLEMENT_NEW_OR_OLD_PATIENT_NODE = "SupplementNewOrOldPatientNode";
    //
    public static final String SUPPLEMENT_CONTINUED_PRESCRIPTION_NODE = "SupplementContinuedPrescriptionNode";
    public static final String SUPPLEMENT_CONSULTATION_NODE = "SupplementConsultationNode";
    /**
     * 查询量表测评结果节点
     */
    public static final String QUERY_SCALE_RESULT_NODE = "queryScaleResultNode";

    /**
     * 量表测评填写结果节点（包含温暖话术 + 推荐药品理由）
     */
    public static final String SCALE_FILL_RESULT_NODE = "scaleFillResultNode";

    /**
     * 药品知识库RAG（查询药品功效）
     */
    public static final String RAG_CHUNKS_MEDICINE_NODE = "ragChunksMedicineNode";

    /**
     * 判断是否需要推荐药品
     */
    public static final String DRUG_RECOMMEND_JUDGE_NODE = "drugRecommendJudgeNode";

    /**
     * action相关节点
     */
    public static final String QUERY_FORECAST_NODE = "queryForecast";
    public static final String QUERY_REWRITE_NODE = "queryRewrite";
    public static final String QUERY_IM_NODE = "queryIm";
    public static final String PRESCRIPTION_PAY_NODE = "prescriptionPayNode";
    public static final String CHAT_OVER_JUDGE_NODE = "chatOverJudgeNode";
    public static final String CHILDREN_MEDICINE_TABOO_NODE = "childrenMedicineTabooNode";
    public static final String OLD_MEDICINE_TABOO_NODE = "oldMedicineTabooNode";
    public static final String GENDER_MEDICINE_TABOO_NODE = "genderMedicineTabooNode";
    public static final String MEDICINE_INCOMPATIBILITY_NODE = "medicineIncompatibilityNode";
    public static final String REASONABLE_PHARMACY_NODE = "reasonablePharmacyNode";
    public static final String QUERY_CURE_RESERVE_DETAIL_NODE = "queryCureReserveDetailNode";
    public static final String RULES_MEDICINE_JUDGE_NODE="RulesMedicineNode";
    public static final String IS_EXIST_CURE_RESERVE_NODE = "isExistCureReserveNode";
    public static final String RULES_TRACKING_NODE="rulesTrackingNode";
    public static final String BIND_DOCTOR_TODAY_NODE = "bindDoctorTodayNode";
}
