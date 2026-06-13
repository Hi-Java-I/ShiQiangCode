package com.drstrong.health.common.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 导诊咨询工单事件
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GuideConsultCreateEventMqMsg extends BaseMessage {

    /**
     * 患者用户中心id
     */
    private Long ucPatientId;

    /**
     * 导诊群id
     */
    private String guideConsultGroupId;

    /**
     * GuideWorkOrderTriggerTypeEnum
     */
    private Integer triggerType;

    /**
     * GuideUserSourceTypeEnum
     */
    private Integer userSource;

}
