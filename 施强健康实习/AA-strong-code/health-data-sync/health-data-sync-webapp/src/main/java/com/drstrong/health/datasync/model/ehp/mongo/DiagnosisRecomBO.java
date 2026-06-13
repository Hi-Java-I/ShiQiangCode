package com.drstrong.health.datasync.model.ehp.mongo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;


@Data
@ApiModel(value = "DiagnosisRecomVO", description = "诊断")
public class DiagnosisRecomBO implements Serializable {
    
    @ApiModelProperty("诊断id")
    private Long id;

    @ApiModelProperty("诊断名称")
    private String diagnosisName;

    @ApiModelProperty("诊断备注")
    private String remark;
}
