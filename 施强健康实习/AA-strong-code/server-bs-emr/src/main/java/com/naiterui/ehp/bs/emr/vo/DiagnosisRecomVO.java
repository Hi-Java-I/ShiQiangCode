package com.naiterui.ehp.bs.emr.vo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "DiagnosisRecomVO", description = "诊断")
@JsonIgnoreProperties(ignoreUnknown = true)
public class DiagnosisRecomVO {

    @ApiModelProperty("诊断Id")
    private Long diagnosisId;

    @ApiModelProperty("处方id")
    private Long recommendId;

    @ApiModelProperty("诊断名称")
    private String diagnosisName;

    @ApiModelProperty("诊断类型")
    private Integer diagnosisType;

    @ApiModelProperty("诊断备注")
    private String remark;

}
