package com.drstrong.health.assistant.model.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
public class WorkOrderDTO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = 1L;

    /**
     * 工单状态 ：空 ：全部 1：待分配 2 待处理 3 处理中 4 已完成 5 已失效
     */
    private Integer orderStatus;
    /**
     * 医生id
     */
    private Long ucDoctorId;
    /**
     * 医助 ID
     */
    private Long ucAssistantId;
    /**
     * 患者+医生姓名,模糊搜索
     */
    private String searchName;
    /**
     * 医生姓名,模糊搜索
     */
    private String ucDoctorName;
    /**
     * 患者姓名,模糊搜索
     */
    private String ucPatientName;
    /**
     * 结束-开始时间
     */
    private Date manageCreateStartTime;
    /**
     * 结束-结束时间
     */
    private Date manageCreateEndTime;
    /**
     * 分配-开始时间
     */
    private Date manageAllotStartTime;
    /**
     * 分配-结束时间
     */
    private Date manageAllotEndTime;
    /**
     * 处理-开始时间
     */
    private Date manageStartStartTime;
    /**
     * 处理-结束时间
     */
    private Date manageStartEndTime;
    /**
     * 结束-开始时间
     */
    private Date manageEndStartTime;
    /**
     * 结束-结束时间
     */
    private Date manageEndEndTime;
    /**
     * 工单过期时间时间
     */
    private Date manageExpireTime;
    /**
     * 事件类型
     */
    private String eventType;
    /**
     *
     * 排序规则
     */
    private String orderBy;

    private Long workOrderId;

    /**
     * 转交标识：0-未转交，1-转交
     */
    private Integer transferFlag;

    /**
     * 转交历史表id集合
     */
    private List<Long> transferDealIdList;

    /**
     * 转交工单id集合
     */
    private List<Long> transferWorkOrderIdList;

    /**
     * 事件id
     */
    private String eventId;

}
