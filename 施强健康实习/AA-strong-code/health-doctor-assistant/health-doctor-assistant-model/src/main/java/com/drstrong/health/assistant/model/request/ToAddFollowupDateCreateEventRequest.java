package com.drstrong.health.assistant.model.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel("待添加复诊日期创建工单请求实体类")
public class ToAddFollowupDateCreateEventRequest implements Serializable {

    @ApiModelProperty("用户中心医生ID")
    private Long ucDoctorId;

    @ApiModelProperty("医生id")
    private Long doctorId;

    @ApiModelProperty("用户中心患者ID")
    private Long ucPatientId;

    @ApiModelProperty("患者id")
    private Long patientId;

    @ApiModelProperty("诊疗记录id")
    private String patientDiseaseId;

    @ApiModelProperty("上传诊疗记录用户类型")
    private Integer accountType;

}
