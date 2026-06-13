package com.drstrong.health.common.mq;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 健管工单创建事件
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssistantCreateEventMqMsg extends BaseMessage {

    @ApiModelProperty("患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty("医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty("私聊群组id")
    private String assistantPatientGroupId;

    @ApiModelProperty("工单类型")
    private Integer workOrderBusinessType;

    @Override
    public String getSerialNumber() {
        return null;
    }

}
