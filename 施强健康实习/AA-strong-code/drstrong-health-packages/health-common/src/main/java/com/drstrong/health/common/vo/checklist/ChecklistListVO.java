package com.drstrong.health.common.vo.checklist;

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
    private Long patientId;

    @ApiModelProperty(value = "患者名字")
    private String patientName;


    @ApiModelProperty(value = "表单状态 数字 ")
    private Integer formStatus;

    @ApiModelProperty(value = "表单状态 ")
    private String formStatusString;


    @ApiModelProperty(value = "上传时间")
    private Date uploadTime;


    @ApiModelProperty(value = "编辑时间")
    private Date editTime;


    @ApiModelProperty(value = "编辑人")
    private String editName;



}
