package com.drstrong.health.common.dto.projectData;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class QuestionnaireStatisticsDTO {

    @ApiModelProperty("阶段")
    private String phase;

    @ApiModelProperty("问卷id")
    private Long scaleId;

    @ApiModelProperty("问卷名称")
    private String formName;

    @ApiModelProperty("未填写数")
    private Integer statusNoFillSumCnt;

    @ApiModelProperty("未完成填写数")
    private Integer statusIncompleteSumCnt ;

    @ApiModelProperty("完成填写数")
    private Integer statusCompleteSumCnt;
}
