package com.drstrong.health.assistant.model.response;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * @Author: zsy
 * @Date: 2024/9/19 19:16
 */
@Data
public class BusinessCalculateResultVo implements Serializable {

    /**
     * 主键
     */
    private Long id;

    /**
     * 业务流水号（全局唯一）
     */
    private String serialNumber;

    /**
     * 业务ID
     */
    private String businessId;

    /**
     * 业务类型-工单绩效
     */
    private String businessType;

    /**
     * 关联id
     */
    private String correlationId;

    /**
     * 用户ID
     */
    private String userId;

    /**
     * 用户角色类型
     */
    private Integer userRoleType;

    /**
     * 所属人部门
     */
    private Long userDept;

    /**
     * 架构层级
     */
    private String content;

    /**
     * 计算类型：处方待购成功服务患者数
     */
    private String calculateType;

    /**
     * 计算结果
     */
    private String calculateResult;

    /**
     * 备注
     */
    private String remarks;

    /**
     * 工单类型
     */
    private Integer workOrderBusinessType;

    /**
     * 工单创建时间
     */
    private String workOrderCreatedOn;

    /**
     * 工单完成时间
     */
    private String workOrderCompleteTime;

}
