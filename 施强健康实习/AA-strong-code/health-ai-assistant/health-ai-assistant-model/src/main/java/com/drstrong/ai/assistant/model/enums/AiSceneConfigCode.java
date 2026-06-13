package com.drstrong.ai.assistant.model.enums;

import com.drstrong.ai.assistant.model.constants.GraphConstant;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author chuangyin
 * @date 2025/10/23 16:25
 * @description 医患场景信息表枚举
 */
@Getter
@AllArgsConstructor
public enum AiSceneConfigCode {

    FOLLOW_UP_TRACK("followupTrack_issuance", "复诊跟踪"),
    FOLLOW_UP_REMINDER("followupReminder_issuance"," 复诊提醒");
    private final String bizType;
    private final String bizDesc;
}
