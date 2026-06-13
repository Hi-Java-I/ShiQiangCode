package com.drstrong.health.common.vo.projectData;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DiagnosisDistributionVO {

    @ApiModelProperty("诊断id")
    private Long diagnosisId;

    @ApiModelProperty("诊断名称")
    private String diagnosisName;

    @ApiModelProperty("数量")
    private Integer cnt;
}
