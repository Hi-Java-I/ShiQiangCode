package com.drstrong.health.common.vo.scale;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "职业女性量表信息")
@ToString(callSuper = true)
public class ProfessionalWomenScaleResult extends ScaleResultBaseInfo {

    @ApiModelProperty(value = "PHQ-9 评估得分")
    private Integer phqRes;

    @ApiModelProperty(value = "GAD-2 评估得分")
    private Integer gadRes;

    @ApiModelProperty(value = "PSQI 评估得分")
    private Integer psqiRes;

    @ApiModelProperty(value = "PHQ-9 评测提示")
    private String phqMsg;

    @ApiModelProperty(value = "GAD-2 评测提示")
    private String gadMsg;

    @ApiModelProperty(value = "PSQI 评测提示")
    private String psqiMsg;

    @ApiModelProperty(value = "症状列表")
    private List<String> diseaseList;

    @ApiModelProperty(value = "是否健康")
    private Boolean healthy;

    @ApiModelProperty(value = "可能存在问题")
    private String thereMayBeIssues;

}

