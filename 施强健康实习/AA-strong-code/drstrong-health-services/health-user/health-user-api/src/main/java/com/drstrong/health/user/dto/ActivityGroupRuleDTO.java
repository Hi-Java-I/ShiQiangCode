package com.drstrong.health.user.dto;


import lombok.Data;

/**
 *
 */
@Data
public class ActivityGroupRuleDTO {


    /**
     * 规则ID
     */
    private Integer id;

    /**
     * 规则类型 type ,
     * 1 推荐处方套餐，2.诊断，3.药品
     */
    private Integer type;

    /**
     * 规则条件 condition equal等于 noEqual 不等于 ，include 包含 ，noInclude
     */
    private String condition;

    /**
     * 规则条件名称
     */
    private String conditionName;

    /**
     * 业务ID
     */
    private String businessId;

    /**
     * 业务名称
     */
    private String businessName;


}
