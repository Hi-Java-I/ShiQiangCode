package com.drstrong.health.assistant.model.response;

import lombok.Data;

import java.io.Serializable;

/**
 * 工单统计VO（批量查询结果）
 * @author chuangyin
 */
@Data
public class WorkOrderStatisticsVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 健管人员ERP编号
     */
    private String erpSn;

    /**
     * 已完成工单数
     */
    private Integer completeCount;

    /**
     * 处理工单数（点击处理）
     */
    private Integer handleCount;

    /**
     * 回滚工单数
     */
    private Integer rollbackCount;
}

