package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * @Author Zan
 * @Create 2025/10/9 16:26
 * @ClassName: PatientBacklogEventBusinessTypeEnum
 * @Description : 患者待办埋点业务类型枚举
 */
@AllArgsConstructor
@Getter
public enum PatientBacklogEventBusinessTypeEnum {

    /**
     * 患者待办埋点业务类型枚举
     */
    PRESCRIPTION_UNPAID_BACKLOG(11, "首页—处方待购待办", "prescriptionUnpaidBacklog", "prescriptionUnpaid"),
    PRESCRIPTION_UNPAID_XUFANG(12, "首页—续方购药", "prescriptionUnpaidXuFang", "prescriptionUnpaid"),
    PRESCRIPTION_UNPAID_MEDICAL_RECORD(13, "首页—诊疗记录", "prescriptionUnpaidMedicalRecord", "prescriptionUnpaid"),
    PRESCRIPTION_UNPAID_MY_PRESCRIPTION(14, "个人中心—我的处方", "prescriptionUnpaidMyPrescription", "prescriptionUnpaid"),
    PRESCRIPTION_UNPAID_MY_ORDER(15, "个人中心—我的订单", "prescriptionUnpaidMyOrder", "prescriptionUnpaid"),
    PRESCRIPTION_UNPAID_IM_CARD(16, "IM—处方卡片", "prescriptionUnpaidImCard", "prescriptionUnpaid"),
    PRESCRIPTION_UNPAID_AI_IM_CARD(17, "私聊—AI助手卡片", "prescriptionUnpaidAiImCard", "prescriptionUnpaid"),


    CURE_RESERVE_BACKLOG(21, "首页—复诊日期待办", "cureReserveBacklog", "cureReserve"),
    CURE_RESERVE_MEDICAL_RECORD(22, "首页—诊疗记录", "cureReserveMedicalRecord", "cureReserve"),
    CURE_RESERVE_IM_CARD(23, "IM—处方卡片", "cureReserveImCard", "cureReserve"),
    CURE_RESERVE_BEFORE_PAID_PRESCRIPTION(24, "支付处方前", "cureReserveBeforePaidPrescription", "cureReserve"),
    CURE_RESERVE_AFTER_PAID_PRESCRIPTION(25, "支付处方后", "cureReserveAfterPaidPrescription", "cureReserve"),
    CURE_RESERVE_IMPROVE_MEDICATION_RECOMMENDATION(16, "完善用药建议", "cureReserveImproveMedicationRecommendation", "cureReserve"),


    XUFANG_REMIND_BACKLOG(31, "首页—续方提醒待办", "xuFangRemindBacklog", "xufangRemind"),
    XUFANG_REMIND_PAID_MEDICAL(32, "首页—续方购药", "xuFangRemindPaidMedical", "xufangRemind"),
    XUFANG_REMIND_MY_PRESCRIPTION(33, "个人中心—我的处方", "xuFangRemindMyPrescription", "xufangRemind"),


    EFFICACY_FOLLOWUP_BACKLOG(41, "首页—疗效跟踪待办", "efficacyFollowUpBacklog", "efficacyFollowup"),
    EFFICACY_FOLLOWUP_MEDICAL_RECORD(42, "首页—诊疗记录", "efficacyFollowUpMedicalRecord", "efficacyFollowup"),
    EFFICACY_FOLLOWUP_IM_CARD(43, "私聊—疗效跟踪卡片", "efficacyFollowUpImCard", "efficacyFollowup"),


    EFFICACY_FEEDBACK_BACKLOG(51, "首页—疗效反馈待办", "efficacyFeedBackBacklog", "efficacyFeedback"),
    EFFICACY_FEEDBACK_MEDICAL_RECORD(52, "首页—诊疗记录", "efficacyFeedBackMedicalRecord", "efficacyFeedback"),
    EFFICACY_FEEDBACK_IM_CARD(53, "私聊—疗效反馈卡片", "efficacyFeedBackImCard", "efficacyFeedback"),


    SCALE_EVALUATION_BACKLOG(61, "首页—量表测评待办", "scaleEvaluationBacklog", "scaleEvaluation"),
    SCALE_EVALUATION_IM_CARD(62, "私聊—量表卡片", "scaleEvaluationImCard", "scaleEvaluation"),

    ;

    private final Integer type;

    private final String value;

    private final String eventType;

    private final String businessType;

    /**
     * 根据type获取枚举
     *
     * @param type 类型
     * @return 枚举
     */
    public static PatientBacklogEventBusinessTypeEnum getByType(Integer type) {
        return Arrays.stream(values())
                .filter(e -> e.getType().equals(type))
                .findFirst()
                .orElse(null);
    }

    /**
     * 根据businessType获取枚举
     *
     * @param businessType 埋点业务类型
     * @return 枚举
     */
    public static PatientBacklogEventBusinessTypeEnum getByBusinessType(String businessType) {
        return Arrays.stream(values())
                .filter(e -> e.getBusinessType().equals(businessType))
                .findFirst()
                .orElse(null);
    }
}
