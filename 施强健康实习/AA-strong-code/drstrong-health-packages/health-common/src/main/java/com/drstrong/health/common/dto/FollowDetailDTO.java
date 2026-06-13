package com.drstrong.health.common.dto;

import lombok.Data;

import java.util.List;

@Data
public class FollowDetailDTO {

    private String stageName;

    private SendRuleInfo sendRuleInfo;

    @Data
    public static class SendRuleInfo {
        private Integer timeNum;
        private List<Rule> ruleList;
        private String sendTime;
        private Integer timeType;
        private Integer sendTimeType;

    }

    @Data
    public static class Rule{
        private Long businessId;
        private String businessName;
        private List<SendRuleType> sendRuleTypeList;
    }

    @Data
    public static class SendRuleType{
        private Integer timeNum;
        private Integer sendRuleType;
    }

}
