package com.drstrong.health.assistant.dto;

import lombok.Data;

import java.util.List;

/**
 * @author chuangyin
 * @date 2026/1/5 15:08
 * @description
 */
@Data
public class HealthManageShiftWarnItemDTO {
    private Long ucUserId;
    private String realName;

    /** 调整休息次数（0->1次数） */
    private Integer restAdjustCount;

    /** 因休息回滚总数 */
    private Integer rollbackTotalCount;

    /** 每次休息区间的回滚数（第1次、第2次...） */
    private List<Integer> rollbackCountPerRest;
}
