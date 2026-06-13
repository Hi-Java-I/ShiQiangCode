package com.drstrong.health.common.model.trace.workOrder;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @Author Zan
 * @Create 2024/11/25 14:00
 * @ClassName: BusinessEventRecordVO
 * @Description : 业务事件记录VO类
 */
@Data
public class BusinessEventRecordVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 修改时间
     */
    private LocalDateTime changedAt;

    /**
     * 是否删除（0：未删除，1：删除）
     */
    private Integer delFlag;

    /**
     * 事件序列号
     */
    private String eventSerialNumber;

    /**
     * 事件分类 工单-workorder
     */
    private String eventCategory;

    /**
     * 业务ID
     */
    private String businessId;

    /**
     * 关联ID
     */
    private String correlationId;

    /**
     * 业务类型（例如：工单）
     */
    private String businessType;

    /**
     * 事件类型
     */
    private String eventType;

    /**
     * 业务描述
     */
    private String eventReason;

    /**
     * 业务内容扩展字段，存储为 JSON
     */
    private String eventContent;

    /**
     * 事件前所属人
     */
    private Long eventBeforeUser;

    /**
     * 事件前所属人部门
     */
    private Long eventBeforeUserDept;

    /**
     * 事件所属人部门ids，包含兼职，多个用,分割
     */
    private String eventBeforeUserDepts;

    /**
     * 事件前所属人类型
     */
    private Long eventBeforeUserType;

    /**
     * 事件所属人
     */
    private Long eventUser;

    /**
     * 事件所属人部门
     */
    private Long eventUserDept;

    /**
     * 事件所属人部门ids，包含兼职，多个用,分割
     */
    private String eventUserDepts;

    /**
     * 事件所属人类型
     */
    private Integer eventUserType;

    /**
     * 事件发生时间
     */
    private LocalDateTime eventTime;

    /**
     * 事件处理状态 0-失败 1-成功
     */
    private Integer eventDealState;

    /**
     * 事件处理重试次数
     */
    private Integer eventDealRetryCount;

    /**
     * 备注
     */
    private String remarks;


}
