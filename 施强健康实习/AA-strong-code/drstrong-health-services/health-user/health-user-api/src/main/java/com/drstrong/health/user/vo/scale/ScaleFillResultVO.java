package com.drstrong.health.user.vo.scale;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/11/22 10:52
 * @ClassName: ScaleFillResultVO
 * @Description : 量表测评结果类
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("量表测评结果类")
public class ScaleFillResultVO {

    @ApiModelProperty("总分")
    private String totalScore;

    @ApiModelProperty("测评结果")
    private List<EvaluationResult> evaluationResults;


    /**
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
