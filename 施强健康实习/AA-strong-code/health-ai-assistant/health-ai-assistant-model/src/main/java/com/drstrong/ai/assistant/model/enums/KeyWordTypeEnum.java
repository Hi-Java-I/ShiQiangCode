package com.drstrong.ai.assistant.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * ai 关键词枚举
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 10:38 2025/8/11
 * @description ：ai 关键词枚举
 */
@Getter
@AllArgsConstructor
public enum KeyWordTypeEnum {

    /**
     * ai 关键词枚举
     */
    PROHIBITED_WORDS("ProhibitedWords", "违禁相关词，避免AI进行服务"),
    KNOWLEDGE_BASE("KnowledgeBase", "基础默认知识，AI服务的一些基础知识"),

    OVER_WORD("overWord", "聊天结束词，用于AI判断是否需要进一步沟通"),
    PRESCRIPTION_SCENE_SERVICE_WORD("prescription_issuance", "待购处方场景服务关键词"),
    UNCONFIRMED_FOLLOW_UP_DATE_WORD("unconfirmedFollowUpDate", "复诊日期未确认场景服务关键字"),
    FOLLOW_UP_REMINDER_WORKFLOW_WORD("", "复诊提醒工作流场景服务关键字"),
    FOLLOW_UP_TRACKING_WORKFLOW_WORD("", "复诊跟踪工作流场景服务关键字"),
    ;

    private String type;
    private String desc;
}
