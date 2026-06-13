package com.drstrong.health.common.mq;

import com.drstrong.health.common.mq.workOrder.base.CommonWorkOrderMqMsg;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liping
 * @since 2023/6/26
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PostSaleFinishInvalidMedicationMqMsg extends CommonWorkOrderMqMsg {

    /**
     * 处方id
     */
    private Long recomId;

    /**
     * 处方类型：1 西药处方 2 中药处方
     */
    private Integer recomType;

    @Override
    public String getSerialNumber() {
        return this.recomId.toString();
    }

}
