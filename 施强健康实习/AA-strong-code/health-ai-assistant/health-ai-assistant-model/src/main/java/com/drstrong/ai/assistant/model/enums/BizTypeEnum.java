package com.drstrong.ai.assistant.model.enums;

import com.drstrong.ai.assistant.model.constants.GraphConstant;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 业务类型枚举
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 10:42 2025/7/4
 * @description ：业务类型枚举
 */
@Getter
@AllArgsConstructor
public enum BizTypeEnum {

    /**
     * 业务类型枚举
     */
    CHAT("chat", "普通问答", GraphConstant.CHAT_GRAPH),
    TRIGGER_SERVICE("triggerService", "触发服务", GraphConstant.TRIGGER_SERVICE_GRAPH),
    PRESCRIPTION_SCENE_SERVICE("prescriptionSceneService", "场景服务", GraphConstant.PRESCRIPTION_GRAPH),
    LLM_JUSTICE("llmJustice", "LLM法官", GraphConstant.LLM_JUSTICE_GRAPH),
    RAG_CHUNK_ADB("ragChunkAdb", "rag文档召回，基于adb", GraphConstant.RGA_CHUNK_ADB_GRAPH),
    REMARK_INTENTION_SERVICE("remarkIntentionService", "根据备注的意图，判断服务", GraphConstant.REMARK_INTENTION_SERVICE_GRAPH),
    CHAT_OVER("chatOver", "聊天对话结束意图判断", GraphConstant.CHAT_OVER_GRAPH),
    REASONABLE_PHARMACY("reasonablePharmacy", "合理用药", GraphConstant.REASONABLE_PHARMACY_GRAPH),
    SCALE_CENTER_FILL_RESULT("scaleCenterFillResult", "量表测评填写结果", GraphConstant.SCALE_CENTER_FILL_RESULT_GRAPH),
    DECISION_MAKER("decisionMaker", "被动决策", GraphConstant.DECISION_MAKER_GRAPH),
    PROACTIVE_DECISION_MAKER("proactiveDecisionMaker", "主动触达决策", GraphConstant.PROACTIVE_DECISION_MAKER_GRAPH),
    UNCONFIRMED_FOLLOW_UP_DATE("unconfirmedFollowUpDate", "复诊日期未确认", GraphConstant.UNCONFIRMED_FOLLOW_UP_DATE_GRAPH),
    UNCONFIRMED_DATE_ACTIVE("unconfirmedDateActive", "复诊日期未确认主动触发", GraphConstant.UNCONFIRMED_DATE_ACTIVE_GRAPH),
    FOLLOW_UP_REMINDER("followUpReminder", "复诊提醒主动触发", GraphConstant.FOLLOW_UP_REMINDER_GRAPH),
    FOLLOW_UP_TRACKING("followUpTracking", "复诊跟踪主动触发", GraphConstant.FOLLOW_UP_TRACKING_GRAPH),
    FOLLOW_UP_REMINDER_WORKFLOW("followUpReminderWorkflow", "复诊提醒工作流", GraphConstant.FOLLOW_UP_REMINDER_WORKFLOW_GRAPH),
    FOLLOW_UP_TRACK_WORKFLOW("followUpTrackWorkflow", "复诊跟踪工作流", GraphConstant.FOLLOW_UP_REMINDER_WORKFLOW_GRAPH),
    PATIENT_PRIVATE_CHAT_WORKFLOW("patientPrivateChatWorkflow", "私聊工作流", GraphConstant.PATIENT_PRIVATE_CHAT_WORKFLOW_GRAPH),
    SUPPLEMENT_MEDICAL_RECORD_ACTIVE("supplementMedicalRecordActive", "填写诊断及复诊日期主动触发", GraphConstant.SUPPLEMENT_MEDICAL_RECORD_ACTIVE_GRAPH),
    SUPPLEMENT_MEDICAL_RECORD_WORKFLOW("supplementMedicalRecordWorkFlow", "填写诊断及复诊日期工作流", GraphConstant.SUPPLEMENT_MEDICAL_RECORD_WORKFLOW_GRAPH),
    FOLLOW_UP_CHUNKS_ADB_MODEL("followUpChunksAdb", "rag文档召回，基于adb", GraphConstant.FOLLOW_UP_CHUNKS_ADB_MODEL_GRAPH),
    ;

    private final String bizType;
    private final String bizDesc;
    private final String graphName;

    public static BizTypeEnum getByBizType(String bizType) {
        return Arrays.stream(values())
                .filter(bizTypeEnum -> bizTypeEnum.bizType.equals(bizType))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("业务类型不存在"));
    }
}
