package com.naiterui.ehp.bs.emr.vo.checklist;

import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class ChecklistListVO {

    @ApiModelProperty(value = "检查单记录Id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @ApiModelProperty(value = "检查单Id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long checklistId;

    @ApiModelProperty(value = "临观活动名称")
    private String clinicalName;

    @ApiModelProperty(value = "随访计划id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long adPlanId;

    @ApiModelProperty(value = "患者id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long patientId;

    @ApiModelProperty(value = "患者名字")
    private String patientName;


    @ApiModelProperty(value = "表单状态 数字 ")
    private Integer formStatus;

    @ApiModelProperty(value = "表单状态 ")
    private String formStatusString;


    @ApiModelProperty(value = "上传时间")
    private Date uploadTime;

    @ApiModelProperty("患者ucId")
    private Long ucPatientId;

    @ApiModelProperty("patientProfileId 就诊人ID")
    private Long patientProfileId;

    @ApiModelProperty("就诊人详情")
    private PatientProfileCommonVO patientProfileCommonVO;

    @ApiModelProperty(value = "编辑时间")
    private Date editTime;


    @ApiModelProperty(value = "编辑人")
    private String editName;

    @ApiModelProperty(value = "创建时间")
    private Date createdAt;

}
