package com.drstrong.health.user.dto;


import lombok.Data;

import java.util.List;

/**
 * 随访计划
 */
@Data
public class ActivityStageInfoDTO {
    /**
     * 阶段名称
     */
    private String stageName;

    /**
     * 发送规则信息
     */
    private ActivitySendRuleInfoDTO sendRuleInfo;



}
