package com.drstrong.health.common.vo.prescription;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


@Data
@ApiModel(value = "处方诊断VO")
public class PrescriptionDiagnosisVO {

    @ApiModelProperty(value = "处方编号")
    private String prescriptionSn;

    @ApiModelProperty(value = "诊断类型(1:西医诊断 2:中医诊断 3:自定义诊断)")
    private Integer diagnosisType;

    @ApiModelProperty(value = "诊断ID")
    private Long diagnosisId;

    @ApiModelProperty(value = "诊断名称")
    private String diagnosisName;

    @ApiModelProperty(value = "诊断编码")
    private String diagnosisCode;

}
