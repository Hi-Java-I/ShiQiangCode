package com.naiterui.ehp.bs.emr.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ChecklistListDTO implements Serializable {

    @ApiModelProperty(value = "页码")
    private Integer pageIndex;

    @ApiModelProperty(value = "条数")
    private Integer pageSize;

    @ApiModelProperty(value = "随访计划id")
    private String adPlanId;

    @ApiModelProperty(value = "检查单Id")
    private Long checklistId;

    @ApiModelProperty(value = "临观活动名称")
    private String clinicalName;

    @ApiModelProperty(value = "患者id")
    private Long patientId;

    @ApiModelProperty(value = "患者姓名")
    private String patientName;

    @ApiModelProperty(value = "处方类型 0线上 1线下")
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

    @ApiModelProperty("搜索字段")
    private String patientProfileSearchKey;

    @ApiModelProperty("就诊人IDs列表")
    private List<Long> patientProfileIds;

}
