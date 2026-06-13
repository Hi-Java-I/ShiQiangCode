package com.naiterui.ehp.bs.recommend.vo.diagnosis;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class CommonlyUseDiagnosisVO {

    @ApiModelProperty("诊断id")
    private Long diagnosisId;

    @ApiModelProperty("诊断名称")
    private String diagnosisName;

    @ApiModelProperty("诊断类型")
    private Integer diagnosisType;

    @ApiModelProperty("诊断代码")
    private String code;

}
