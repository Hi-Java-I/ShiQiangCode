package com.drstrong.health.user.dto;


import lombok.Data;

import java.util.List;

/**
 * 入组条件
 */
@Data
public class ActivityAllRuleGroupDTO {

    /**
     * 规则列表
     */
    private List<ActivityRuleGroupDTO> ruleGroup;

    /**
     * 规则关系列表
     */
    private List<RuleRelationDTO> ruleCondition;


}
