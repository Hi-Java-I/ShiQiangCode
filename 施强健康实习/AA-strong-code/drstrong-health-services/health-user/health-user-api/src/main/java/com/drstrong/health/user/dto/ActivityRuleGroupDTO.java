package com.drstrong.health.user.dto;


import lombok.Data;

import java.util.List;

/**
 * 活动组的规则分组
 */
@Data
public class ActivityRuleGroupDTO {


    /**
     * 规则组ID
     */
    private int id;

    /**
     * 规则列表
     */
    private List<ActivityGroupRuleDTO> rule;

    /**
     * 规则条件列表
     */
    private List<RuleRelationDTO> ruleCondition;


}
