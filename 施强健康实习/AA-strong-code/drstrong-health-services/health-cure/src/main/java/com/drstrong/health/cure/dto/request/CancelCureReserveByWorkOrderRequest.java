package com.drstrong.health.cure.dto.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel(value = "CancelCureReserveByWorkOrderRequest", description = "工单核销复诊预约单参数")
public class CancelCureReserveByWorkOrderRequest implements Serializable {

    @ApiModelProperty("核销预约单日期")
    private String completeCureReserveDate;
    @ApiModelProperty("复诊行为类型：1-发起问诊，2-门诊病历，3-开具处方，4-续方")
    private Integer completeCureActionType;
    @ApiModelProperty("复诊行为id")
    private String completeCureActionId;

    @ApiModelProperty("扫码id")
    private Long scanId;
    @ApiModelProperty("有效扫码-判定行为类型：2-门诊病历，3-处方")
    private Integer scanCureActionType;
    @ApiModelProperty("有效扫码-判定行为id")
    private String scanCureActionId;

    @ApiModelProperty("患者id")
    private Long patientId;
    @ApiModelProperty("医生id")
    private Long doctorId;
    @ApiModelProperty("患者用户中心id")
    private Long ucPatientId;
    @ApiModelProperty("医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty("工单id")
    private Long workOrderId;

}
