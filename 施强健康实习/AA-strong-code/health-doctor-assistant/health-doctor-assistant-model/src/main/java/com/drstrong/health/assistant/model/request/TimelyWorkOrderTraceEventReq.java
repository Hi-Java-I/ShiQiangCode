package com.drstrong.health.assistant.model.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TimelyWorkOrderTraceEventReq implements Serializable {

    /**
     * 工单id
     */
    private Long workOrderId;

    /**
     * 工单类型
     */
    private Integer workOrderType;

    /**
     * 业务id
     */
    private String businessId;

    /**
     * 业务类型
     */
    private String businessType;

    /**
     * 工单事件类型
     */
    private String eventType;

    /**
     * 0系统分配 1人工转交
     */
    private Integer transferFlag;

    /**
     * 转交人ucId
     */
    private Long transferUcUserId;

    /**
     * 转交人姓名
     */
    private String transferUserName;

    /**
     * 接受人ucId
     */
    private Long acceptUcUserId;

    /**
     * 接受人姓名
     */
    private String acceptUserName;

}
