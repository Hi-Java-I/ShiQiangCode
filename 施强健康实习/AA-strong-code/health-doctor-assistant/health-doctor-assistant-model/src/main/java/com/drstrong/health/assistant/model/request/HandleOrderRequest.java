package com.drstrong.health.assistant.model.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author xushaohua
 * @since 2022-1-5
 */
@Data
@ApiModel("处理工单请求实体类")
public class HandleOrderRequest implements Serializable {

    @ApiModelProperty(value = "工单id", required = true)
    @NotNull(message = "工单id不能为空")
    private Long workOrderId;

    @ApiModelProperty(value = "处理工单标识，为true时修改工单状态为处理中，默认为false", required = true)
    private boolean handleFlag = false;

    @ApiModelProperty(value = "医生用户中心id", required = false)
    private Long ucDoctorId;

    @ApiModelProperty("健管工单子状态: 1-已解决 2-未解决 3-无需解决")
    private Integer completeState;

    @ApiModelProperty(value = "新旧工单兼容处理字段", required = true)
    private boolean compatibleHandleFlag = false;

    /*@ApiModelProperty("医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty(value = "患者id", required = true)
    private Long patientId;

    @ApiModelProperty("患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty(value = "事件规则id", required = true)
    private String eventId;

    @ApiModelProperty("医患群组id")
    private Long doctorPatientGroupId;

    @ApiModelProperty("私聊群组id")
    private Long assistantPatientGroupId;

    @ApiModelProperty(value = "工单事件触发业务id", required = true)
    private String businessId;

    @ApiModelProperty("工单事件触发业务扩展")
    private String businessExtend;*/

}
