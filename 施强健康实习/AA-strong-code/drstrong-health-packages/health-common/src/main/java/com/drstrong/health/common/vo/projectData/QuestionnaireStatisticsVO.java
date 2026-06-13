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
public class QuestionnaireStatisticsVO {

    @ApiModelProperty("问卷填写状态 填写未完成/已完成")
    private String status;

    @ApiModelProperty("阶段")
    private String phase;

    @ApiModelProperty("阶段名称")
    private String phaseName;

    @ApiModelProperty("数量")
    private Integer cnt;

}
