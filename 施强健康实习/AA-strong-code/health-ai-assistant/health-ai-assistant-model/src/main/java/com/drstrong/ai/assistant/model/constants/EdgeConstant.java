package com.drstrong.ai.assistant.model.constants;

/**
 * edge相关静态常量
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 15:09 2025/7/8
 * @description ：edge相关静态常量
 */
public class EdgeConstant {

    public static final String QUESTION_JUDGE_EDGE = "questionJudgeEdge";
    public static final String PRESCRIPTION_PAY_EDGE = "prescriptionPayEdge";
    public static final String PRESCRIPTION_PAY_INTENTION_EDGE = "prescriptionPayIntentionEdge";
    public static final String PRESCRIPTION_UN_PAY_INTENTION_EDGE = "prescriptionUnPayIntentionEdge";
    public static final String TRIGGER_SERVICE_EDGE = "triggerServiceEdge";
    public static final String RAG_JUDGE_EDGE = "ragJudgeEdge";
    public static final String ANSWER_PROTECT_JUDGE_EDGE = "answerProtectJudgeEdge";
    public static final String AGE_JUDGE_EDGE = "ageJudgeEdge";
    public static final String DRUG_RECOMMEND_JUDGE_EDGE = "drugRecommendJudgeEdge";
    public static final String IN_PROGRESS_JUDGE_EDGE = "inProgressJudgeEdge";
    public static final String UNCONFIRMED_QUESTION_JUDGE_EDGE = "unconfirmedQuestionJudgeEdge";
    public static final String UNCONFIRMED_INTENTION_JUDGE_EDGE = "unconfirmedIntentionJudgeEdge";
    public static final String UNCONFIRMED_RAG_JUDGE_EDGE = "unconfirmedRagJudgeEdge";

    /**
     * 复诊提醒
     */
    public static final String REMINDER_EFFICACY_JUDGE_EDGE = "reminderEfficacyJudgeEdge";
    public static final String REMINDER_REQUIRE_PRESCRIPTION_EDGE = "reminderRequirePrescriptionEdge";
    public static final String REMINDER_CLEAR_EFFICACY_JUDGE_EDGE= "reminderClearEfficacyJudgeEdge";
    public static final String REMINDER_NO_LONGER_EDGE="reminderNoLongerEdge";
    public static final String REMINDER_WISH_JUDGE_EDGE = "reminderWishJudgeEdge";
    public static final String REMINDER_RULES_MEDICINE_JUDGE_EDGE="reminderRulesMedicineJudgeEdge";
    public static final String REMINDER_QUESTION_JUDGE_EDGE="reminderQuestionJudgeEdge";
    public static final String REMINDER_RAG_JUDGE_EDGE = "reminderRagJudgeEdge";
    /**
     * 私聊工作流
     */
    public static final String PATIENT_PRIVATE_QUESTION_EDGE = "patientPrivateQuestionEdge";
    public static final String PATIENT_PRIVATE_RAG_EDGE = "patientPrivateRagEdge";
    public static final String PATIENT_INTENTION_EDGE = "patientIntentionEdge";
    public static final String PATIENT_PRIVATE_DOCTOR_QUESTION_EDGE="patientPrivateDoctorQuestionEdge";
    public static final String PATIENT_PRIVATE_SUPPLEMENT_MEDICAL_EDGE="patientPrivateSupplementMedicalEdge";
    public static final String IS_EXIST_CURE_RESERVE_EDGE = "isExistCureReserveEdge";

    /**
     * 填写诊断及复诊日期工作流
     */
    public static final String SUPPLEMENT_QUESTION_EDGE = "supplementQuestionEdge";
    public static final String SUPPLEMENT_RAG_EDGE = "supplementRagEdge";
    public static final String SUPPLEMENT_PATIENT_INTENTION_EDGE = "supplementPatientIntentionEdge";
}
