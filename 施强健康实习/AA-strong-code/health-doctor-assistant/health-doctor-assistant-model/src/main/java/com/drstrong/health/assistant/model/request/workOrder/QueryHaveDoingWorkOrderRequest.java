package com.drstrong.health.assistant.model.request.workOrder;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author liping
 * @since 2023/12/05
 */
@Data
@ApiModel("查询是否存在进行中的工单请求类")
public class QueryHaveDoingWorkOrderRequest {

    @ApiModelProperty(value = "医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty(value = "患者用户中心id")
    private Long ucPatientId;

}
