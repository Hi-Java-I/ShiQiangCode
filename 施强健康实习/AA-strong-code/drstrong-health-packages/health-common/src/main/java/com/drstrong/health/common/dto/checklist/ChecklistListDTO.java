package com.drstrong.health.common.dto.checklist;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class ChecklistListDTO {

    @ApiModelProperty(value = "页码")
    private Integer pageIndex;

    @ApiModelProperty(value = "条数")
    private Integer pageSize;

    @ApiModelProperty(value = "随访计划id")
    private Long adPlanId;

    @ApiModelProperty(value = "检查单Id")
    private Long checklistId;

    @ApiModelProperty(value = "临观活动名称")
    private String clinicalName;

    @ApiModelProperty(value = "患者id")
    private Long patientId;

    @ApiModelProperty(value = "处方类型 1线上 2线下")
    private Integer recommendType;

    @ApiModelProperty(value = "录入状态 1已录入 2未录入")
    private Integer formStatus;

    @ApiModelProperty(value = "编辑开始时间")
    private String editStartTime;

    @ApiModelProperty(value = "编辑截止时间")
    private String editEndTime;

    @ApiModelProperty(value = "上传开始时间")
    private String uploadStartTime;

    @ApiModelProperty(value = "上传截止时间")
    private String uploadEndTime;

    @ApiModelProperty(value = "编辑时间")
    private List<String> editTime;

    @ApiModelProperty(value = "上传时间")
    private List<String> uploadTime;

    @ApiModelProperty(value = "编辑人id")
    private String editId;

    @ApiModelProperty(value = "编辑人名字")
    private String editName;





}
