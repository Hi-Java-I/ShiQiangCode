package com.drstrong.health.common.response.projectData;

import com.drstrong.health.common.dto.projectData.GNQQuestionnaireDetailDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QuestionnaireResultStatisticsResponse {

    @ApiModelProperty(value = "问卷收集数")
    private Integer questionnaireCollectionCnt;

    @ApiModelProperty(value = "例数之和")
    private Integer exampleCnt;

    @ApiModelProperty(value = "有效率")
    private String effectivenessRate;

    @ApiModelProperty(value = "不良反应数")
    private Integer adverseReactionCnt;

    @ApiModelProperty(value = "不良反应率")
    private String adverseReactionRate;

    @ApiModelProperty(value = "GNQ问卷结果统计")
    private List<GNQQuestionnaireDetailDTO> gnqQuestionnaireResult;

    public void setAdverseReactionCnt(Integer adverseReactionCnt) {
        this.adverseReactionCnt = adverseReactionCnt;
        if (Objects.nonNull(questionnaireCollectionCnt) && questionnaireCollectionCnt > 0) {
            this.adverseReactionRate = adverseReactionCnt != null ? new BigDecimal(adverseReactionCnt).multiply(new BigDecimal(100)).divide(new BigDecimal(questionnaireCollectionCnt), 2, RoundingMode.HALF_UP).toPlainString() + "%" : "0.00%";
        }

    }

    public void setExampleCnt(Integer exampleCnt) {
        this.exampleCnt = exampleCnt;
        if (Objects.nonNull(questionnaireCollectionCnt) && questionnaireCollectionCnt > 0) {
            this.effectivenessRate = exampleCnt != null ? new BigDecimal(exampleCnt).multiply(new BigDecimal(100)).divide(new BigDecimal(questionnaireCollectionCnt), 2, RoundingMode.HALF_UP).toPlainString() + "%" : "0.00%";
        }

    }
}
