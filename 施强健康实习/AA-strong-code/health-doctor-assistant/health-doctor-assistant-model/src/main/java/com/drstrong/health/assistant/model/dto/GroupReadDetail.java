package com.drstrong.health.assistant.model.dto;

import lombok.Data;

/**
 * @Author qjf
 * @Date 2025/01/06/17:40
 */
@Data
public class GroupReadDetail {
    private Integer groupType;
    private String groupId;
    private Long lastMsgId;
    private Boolean read;
}
