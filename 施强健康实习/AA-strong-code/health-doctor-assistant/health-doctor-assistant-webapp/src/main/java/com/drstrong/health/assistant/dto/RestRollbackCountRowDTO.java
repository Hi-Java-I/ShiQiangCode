package com.drstrong.health.assistant.dto;

import lombok.Data;

/**
 * @author chuangyin
 * @date 2026/1/5 15:08
 * @description
 */
@Data
public class RestRollbackCountRowDTO {
    private Long ucUserId;
    private Integer restIndex;
    private Integer rollbackCount;
}
