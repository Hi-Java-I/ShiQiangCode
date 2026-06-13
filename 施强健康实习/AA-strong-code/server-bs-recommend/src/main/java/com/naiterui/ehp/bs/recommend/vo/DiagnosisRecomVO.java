package com.naiterui.ehp.bs.recommend.vo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@ApiModel(value = "DiagnosisRecomVO", description = "诊断")
public class DiagnosisRecomVO {

    @ApiModelProperty("诊断Id")
    private Long diagnosisId;

    @ApiModelProperty("处方id")
    private Long recommendId;

    @ApiModelProperty("诊断名称必须")
    private String diagnosisName;

    @ApiModelProperty("诊断类型")
    private Integer diagnosisType;

    @ApiModelProperty("gb21中医诊断名称")
    private String gb21DiagnosisName;

    @ApiModelProperty("诊断备注必须")
    private String remark;



}
