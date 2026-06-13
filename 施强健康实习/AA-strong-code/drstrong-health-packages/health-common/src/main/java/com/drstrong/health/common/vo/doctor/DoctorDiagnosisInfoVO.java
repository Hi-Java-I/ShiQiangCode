package com.drstrong.health.common.vo.doctor;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author liuyi
 */
@Data
public class DoctorDiagnosisInfoVO {

    @ApiModelProperty("诊断id")
    private Long diagnosisId;

    @ApiModelProperty("诊断名称")
    private String diagnosisName;

    @ApiModelProperty("诊断类型")
    private Integer diagnosisType;

    @ApiModelProperty("使用频率")
    private Integer frequency;
}
