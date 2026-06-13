package com.drstrong.health.common.model.trace.workOrder;

import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @Author Zan
 * @Create 2024/11/25 13:59
 * @ClassName: BusinessEventRecordQueryRequest
 * @Description : 业务事件记录query
 */
@Data
@Accessors(chain = true)
public class BusinessEventRecordQueryRequest {

    /**
     * 业务id
     */
    private String businessId;

    /**
     * 业务ids
     */
    private List<String> businessIds;

    /**
     * 事件序列号
     */
    private String eventSerialNumber;

    /**
     * 关联id
     */
    private String correlationId;

    /**
     * 事件类型
     */
    private String eventCategory;

    /**
     * 事件分类列
     */
    private List<String> eventCategorys;

    /**
     * 事件类型
     */
    private String eventType;

    /**
     * 事件类型集合
     */
    private List<String> eventTypes;

    /**
     * 事件所属人
     */
    private Long eventUser;

    /**
     * 事件开始时间
     */
    private LocalDateTime eventStartTime;

    /**
     * 事件结束时间
     */
    private LocalDateTime eventEndTime;
}

