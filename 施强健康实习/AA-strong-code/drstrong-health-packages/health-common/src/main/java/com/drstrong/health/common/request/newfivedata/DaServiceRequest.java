package com.drstrong.health.common.request.newfivedata;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("医助服务request")
public class DaServiceRequest extends DataComponentRequest{

    @ApiModelProperty("服务人类型，1-BD，2-健管")
    private Integer businessType;

    @ApiModelProperty("服务对象类型，1-医生，2-患者")
    private Integer serviceObjectType;

    @ApiModelProperty("服务类型，1-拜访，2-陪诊，3-私聊小结，4-工单")
    private Integer serverType;

    @ApiModelProperty("服务id，来源于相应服务源表的id")
    private Long serverId;

    @ApiModelProperty("患者ID")
    private Long patientId;

}
