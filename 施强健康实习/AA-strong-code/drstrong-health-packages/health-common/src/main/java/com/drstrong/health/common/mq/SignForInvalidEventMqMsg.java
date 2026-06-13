package com.drstrong.health.common.mq;

import com.drstrong.health.common.mq.workOrder.base.CommonInvalidWorkOrderMqMsg;
import lombok.*;

import java.util.Date;

@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SignForInvalidEventMqMsg extends CommonInvalidWorkOrderMqMsg {
    private String serialNumber;
}
