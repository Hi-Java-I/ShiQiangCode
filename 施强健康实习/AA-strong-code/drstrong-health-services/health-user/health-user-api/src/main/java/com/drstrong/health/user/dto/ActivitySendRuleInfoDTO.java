package com.drstrong.health.user.dto;


import lombok.Data;

import java.util.List;

/**
 * 活动组的规则分组
 */
@Data
public class ActivitySendRuleInfoDTO {
    /**
     * 发送时间类型 1 入组后 2  首次签收药品后 3处方购买 4补充诊疗记录
     */
    private Integer sendTimeType;
    /**
     * 时间数量
     */
    private Integer timeNum;
    /**
     * 时间类型  1,天 2 周 3 月
     */
    private Integer timeType;
    /**
     * 发送时间
     */
    private String sendTime;


    /**
     * 规则列表
     */
    private List<ActivitySendRuleDTO> ruleList;



}
