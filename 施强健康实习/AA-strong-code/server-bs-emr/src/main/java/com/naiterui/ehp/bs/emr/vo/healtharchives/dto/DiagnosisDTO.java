package com.naiterui.ehp.bs.emr.vo.healtharchives.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author zkp
 * @Date 2022/6/15 15:39
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class DiagnosisDTO {
    @ApiModelProperty(value = "诊断id")
    private Long diagnosisId;

    @ApiModelProperty(value = "诊断名称")
    private String diagnosisName;

    @ApiModelProperty(value = "诊断类型 1-西医 2-中医 3-自定义")
    private Integer diagnosisType;

    @ApiModelProperty(value = "诊断备注")
    private String diagnosisRemark;
}
