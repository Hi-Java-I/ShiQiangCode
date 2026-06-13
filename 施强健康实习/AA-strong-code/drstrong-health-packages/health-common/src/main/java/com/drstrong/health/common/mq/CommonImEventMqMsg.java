package com.drstrong.health.common.mq;

import com.drstrong.health.common.mq.workOrder.base.CommonWorkOrderMqMsg;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;

@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CommonImEventMqMsg extends CommonWorkOrderMqMsg {

    public static Integer NEW_IM = 1;

    public static Integer RECALL_IM = 2;
    private String groupId;

    private Long ucDoctorId;

    private Long ucPatientId;

    @ApiModelProperty("1:新增消息 2:消息撤回")
    private Integer imEventType;

    private Integer businessType;

    private Date workOrderCreatTime;
}
