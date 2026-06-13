package com.drstrong.health.common.mq;

import com.drstrong.health.common.mq.support.IMqMessage;
import lombok.Data;

/**
 * 创建随访计划  mq
 */
@Data
public class CreatePlanMqMsg extends BaseMessage {

    private static final long serialVersionUID = 1L;

    /**
     * 处方类型：1 西药处方 2 中药处方
     */
    private Integer presType;

    /**
     * 处方id
     */
    private Long presId;

    @Override
    public String getSerialNumber() {
        return this.presId.toString();
    }
}
