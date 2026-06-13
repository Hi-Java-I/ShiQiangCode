package com.drstrong.health.common.dto.projectData;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GNQQuestionnaireDetailDTO {

    @ApiModelProperty(value = "问卷总数")
    private Integer questionnaireCollectionCnt;

    @ApiModelProperty(value = "诊断组")
    private String diagnosisGroupCode;

    @ApiModelProperty(value = "诊断组名称")
    private String diagnosisGroupName;

    @ApiModelProperty(value = "改善数")
    private Integer improveCnt;

    @ApiModelProperty(value = "改善率")
    private String improveRate;


    public void setImproveCnt(Integer improveCnt) {
        this.improveCnt = improveCnt;
        if (Objects.nonNull(this.questionnaireCollectionCnt) && this.questionnaireCollectionCnt > 0) {
            if (improveCnt != null) {
                BigDecimal percent = new BigDecimal(improveCnt)
                        .multiply(new BigDecimal(100))
                        .divide(new BigDecimal(this.questionnaireCollectionCnt), 2, RoundingMode.HALF_UP);
                this.improveRate = percent + "%";
            } else {
                this.improveRate = "0.00%";
            }
        }
    }
}
