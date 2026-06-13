package com.drstrong.health.assistant.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Date;

/**
 * @author chuangyin
 * @date 2026/1/5 15:07
 * @description
 */
@Data
@AllArgsConstructor
public class RestIntervalRowDTO {

    private Long ucUserId;
    /** 第几次休息（从1开始） */
    private Integer restIndex;

    /** 休息开始（0->1 created_at） */
    private Date restStart;

    /** 休息结束（下一次1->0 created_at；若无则窗口结束） */
    private Date restEnd;
}
