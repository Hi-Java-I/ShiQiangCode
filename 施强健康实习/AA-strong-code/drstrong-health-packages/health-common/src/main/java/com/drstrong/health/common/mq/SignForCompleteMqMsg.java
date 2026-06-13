package com.drstrong.health.common.mq;

import com.drstrong.health.common.mq.workOrder.base.CommonCreateWorkOrderMqMsg;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SignForCompleteMqMsg extends CommonCreateWorkOrderMqMsg {

    private static final long serialVersionUID = -3054683697543946874L;

    private String recomSn;

    private Boolean sendSecondMsgFlag;
}
