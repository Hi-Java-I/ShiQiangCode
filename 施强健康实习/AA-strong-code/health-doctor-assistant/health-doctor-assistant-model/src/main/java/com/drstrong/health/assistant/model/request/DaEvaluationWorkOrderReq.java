package com.drstrong.health.assistant.model.request;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

/**
 * @Author: zsy
 * @Date: 2024/9/18 19:18
 */
@Data
public class DaEvaluationWorkOrderReq implements Serializable {

    /**
     * 工单ID集合
     */
    private List<Long> workOrderIds;

    /**
     * 评价状态
     */
    private Integer evaluateStatus;

    /**
     * 医生助手id
     */
    private Long ucDoctorAssistantId;

    /**
     * 评价结果
     */
    private List<Integer> evaluateResults;

    /**
     * 评价时间
     */
    private LocalDate evaluateTimeState;
    private LocalDate evaluateTimeEnd;

}
