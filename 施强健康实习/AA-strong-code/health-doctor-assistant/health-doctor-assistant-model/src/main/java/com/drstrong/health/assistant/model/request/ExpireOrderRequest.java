package com.drstrong.health.assistant.model.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author liping
 * @since 2021/12/28
 */
@Data
@ApiModel("失效工单请求实体类")
public class ExpireOrderRequest {

    @ApiModelProperty(value = "医生id")
    private Long doctorId;

    @ApiModelProperty(value = "患者id")
    private Long patientId;

    @ApiModelProperty(value = "事件规则id", required = true)
    private String eventId;

    @ApiModelProperty("患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty("医患群组id")
    private String doctorPatientGroupId;

    @ApiModelProperty(value = "工单事件触发业务id", required = true)
    private String businessId;

}
