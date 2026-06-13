package com.drstrong.health.common.mq;

import com.drstrong.health.common.mq.workOrder.base.CommonWorkOrderMqMsg;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CommonInvalidEventMqMsg extends CommonWorkOrderMqMsg {

    public static final Integer INVALID_TYPE_IM = 1;

    public static final Integer INVALID_TYPE_TCCC =2;
    private Long ucDoctorId;

    private Long ucPatientId;
    @ApiModelProperty("失效类型 1:IM消息 2:虚拟电话")
    private Integer invalidType;

}
