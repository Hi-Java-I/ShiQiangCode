package com.drstrong.health.common.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CalculatePrePriceMsg extends BaseMessage {

    /**
     * 联合处方父编号
     */
    private String parentInstanceSn;

}
