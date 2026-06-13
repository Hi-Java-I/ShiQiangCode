package com.drstrong.health.common.vo.scale;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/10/22 9:28
 * @ClassName: ScaleCenterAdvanceConsultationSummaryVO
 * @Description : 量表测评预病历小结详情VO
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ScaleCenterAdvanceConsultationSummaryVO {

    @ApiModelProperty("量表名称")
    private String scaleName;

    @ApiModelProperty("量表结果详情URL")
    private String scaleResultUrl;

    @ApiModelProperty("量表测评结果详情")
    private List<EvaluationResult> evaluationResults;

    /**
     * 量表测评结果详情
     * 组装：label +‘评测：’ + value + ‘分，’+ tips
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class EvaluationResult {

        @ApiModelProperty("评测")
        private String label;

        @ApiModelProperty("得分")
        private String value;

        @ApiModelProperty("提示")
        private String tips;
    }
}
