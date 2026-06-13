package com.drstrong.ai.assistant.model.constants;

/**
 * graph静态常量
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 19:01 2025/7/3
 * @description ：graph静态常量
 */
public class GraphConstant {

    public static final String PRESCRIPTION_GRAPH = "prescriptionGraph";
    public static final String PRESCRIPTION_GRAPH_NAME = "处方待购工作流";

    public static final String PRESCRIPTION_PARALLEL_GRAPH = "prescriptionParallelGraph";
    public static final String PRESCRIPTION_PARALLEL_GRAPH_NAME = "处方并行工作流";

    public static final String TRIGGER_SERVICE_GRAPH = "triggerServiceGraph";
    public static final String TRIGGER_SERVICE_GRAPH_NAME = "触发服务工作流";

    public static final String CHAT_GRAPH = "chatGraph";
    public static final String CHAT_GRAPH_NAME = "普通问答工作流";

    public static final String LLM_JUSTICE_GRAPH = "llmJusticeGraph";
    public static final String LLM_JUSTICE_GRAPH_NAME = "LLM法官工作流";

    public static final String RGA_CHUNK_ADB_GRAPH = "rgaChunkAdbGraph";
    public static final String RGA_CHUNK_ADB_GRAPH_NAME = " rag-chunk-adb 工作流";

    public static final String REMARK_INTENTION_SERVICE_GRAPH = "remarkIntentionServiceGraph";
    public static final String REMARK_INTENTION_SERVICE_GRAPH_NAME = "根据备注的意图，判断服务";

    public static final String CHAT_OVER_GRAPH = "chatOverGraph";
    public static final String CHAT_OVER_GRAPH_NAME = "聊天对话结束意图判断";

    public static final String REASONABLE_PHARMACY_GRAPH = "reasonablePharmacyGraph";
    public static final String REASONABLE_PHARMACY_GRAPH_NAME = "合理用药工作流";

    public static final String SCALE_CENTER_FILL_RESULT_GRAPH = "scaleCenterFillResultGraph";
    public static final String SCALE_CENTER_FILL_RESULT_GRAPH_NAME = "量表测评填写结果工作流";

    public static final String DECISION_MAKER_GRAPH = "decisionMakerGraph";
    public static final String DECISION_MAKER_GRAPH_NAME = "决策工作流";

    public static final String PROACTIVE_DECISION_MAKER_GRAPH = "proactiveDecisionMaker";
    public static final String PROACTIVE_DECISION_MAKER_GRAPH_NAME = "主动决策工作流";

    public static final String UNCONFIRMED_FOLLOW_UP_DATE_GRAPH = "unconfirmedFollowUpDateGraph";
    public static final String UNCONFIRMED_FOLLOW_UP_DATE_GRAPH_NAME = "复诊日期未确认工作流";

    public static final String UNCONFIRMED_DATE_ACTIVE_GRAPH = "unconfirmedDateActiveGraph";
    public static final String UNCONFIRMED_DATE_ACTIVE_GRAPH_NAME = "复诊日期未确认主动触发工作流";

    public static final String FOLLOW_UP_REMINDER_GRAPH = "followUpReminderGraph";
    public static final String FOLLOW_UP_REMINDER_GRAPH_NAME = "复诊提醒主动触发工作流";

    public static final String FOLLOW_UP_TRACKING_GRAPH = "followUpTrackingGraph";
    public static final String FOLLOW_UP_TRACKING_GRAPH_NAME = "复诊跟踪主动触发工作流";

    public static final String FOLLOW_UP_REMINDER_WORKFLOW_GRAPH = "followUpReminderWorkflowGraph";
    public static final String FOLLOW_UP_REMINDER_WORKFLOW_GRAPH_NAME = "复诊提醒工作流";

    public static final String PATIENT_PRIVATE_CHAT_WORKFLOW_GRAPH = "patientPrivateChatWorkflowGraph";
    public static final String PATIENT_PRIVATE_CHAT_WORKFLOW_GRAPH_NAME = "患者私聊工作流";

    public static final String SUPPLEMENT_MEDICAL_RECORD_WORKFLOW_GRAPH = "supplementMedicalRecordWorkFlowGraph";
    public static final String SUPPLEMENT_MEDICAL_RECORD_WORKFLOW_GRAPH_NAME = "填写诊断及复诊日期工作流";

    public static final String SUPPLEMENT_MEDICAL_RECORD_ACTIVE_GRAPH = "supplementMedicalRecordActiveGraph";
    public static final String SUPPLEMENT_MEDICAL_RECORD_ACTIVE_GRAPH_NAME = "填写诊断及复诊日期主动触发工作流";

    public static final String FOLLOW_UP_CHUNKS_ADB_MODEL_GRAPH = "followUpChunksAdb";
    public static final String FOLLOW_UP_CHUNKS_ADB_MODEL_GRAPH_NAME = "followUpChunksAdb工作流";
}
