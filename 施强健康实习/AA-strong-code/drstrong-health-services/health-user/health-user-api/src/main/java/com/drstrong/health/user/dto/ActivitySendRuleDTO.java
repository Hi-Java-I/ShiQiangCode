package com.drstrong.health.user.dto;


import lombok.Data;

import java.util.List;

/**
 * 活动组的规则分组
 */
@Data
public class ActivitySendRuleDTO {


    /**
     * 规则类型列表
     */
    private List<ActivitySendRuleTypeDTO> sendRuleTypeList;

    /**
     * 业务ID
     */
    private Long businessId;

    /**
     * 业务名称
     */
    private String businessName;


}
