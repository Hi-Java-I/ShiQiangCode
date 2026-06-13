package com.drstrong.health.assistant.model.dto;

import lombok.Data;

/**
 * @Author qjf
 * @Date 2025/01/06/11:29
 */
@Data
public class GroupReadStatusDTO {
    private Integer groupType; // 群组类型
    private Boolean isRead;
}
