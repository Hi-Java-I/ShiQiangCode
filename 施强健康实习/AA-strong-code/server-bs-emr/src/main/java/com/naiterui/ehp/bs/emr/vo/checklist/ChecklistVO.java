package com.naiterui.ehp.bs.emr.vo.checklist;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.naiterui.ehp.bs.emr.entity.mongo.PatientDisease;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 检查表单详情数据
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ChecklistVO implements Serializable {

    @ApiModelProperty(value = "检查单记录ID")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @ApiModelProperty(value = "指标列表")
    private List<ChecklistDetailVO> questions;

    @ApiModelProperty(value = "轮播图")
    private List<String> urls;

    @ApiModelProperty(value = "检查单上传时间")
    private String uploadTime;

    @ApiModelProperty(value = "检查单发送时间")
    private String sendTime;

    @ApiModelProperty(value = "检查单发送时间")
    private String editTime;

    @ApiModelProperty(value = "随访计划id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long adPlanId;

    @ApiModelProperty(value = "处方Id")
    private Long recommendId;

    @ApiModelProperty(value = "检查单状态")
    private Integer checklistStatus;

    @ApiModelProperty("检查单文件信息")
    private List<PatientDisease.FileVO> urlFileList;
}
