package com.drstrong.health.common.mq;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 随访待确认
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkOrderAutoCompleteMqMsg extends BaseMessage {


    /**
     * 工单id
     *
     */
    private Long workOrderId;

    @Override
    public String getSerialNumber() {
        return this.workOrderId + "";
    }
}
