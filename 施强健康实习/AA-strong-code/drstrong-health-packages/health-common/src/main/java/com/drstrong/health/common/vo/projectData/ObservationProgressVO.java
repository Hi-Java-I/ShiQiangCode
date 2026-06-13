package com.drstrong.health.common.vo.projectData;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ObservationProgressVO {

    @ApiModelProperty(value = "药品组名称")
    private String medicineGroupName;

    @ApiModelProperty(value = "药品组id")
    private Long medicineGroupId;

    @ApiModelProperty(value = "有效病历数")
    private Integer caseCnt;

    @ApiModelProperty(value = "基准数")
    private Integer baseCnt;

    @ApiModelProperty(value = "进度")
    private BigDecimal progressRate;


    public void setBaseCnt(Integer baseCnt) {
        this.baseCnt = baseCnt;
        if (baseCnt != null && baseCnt != 0) {
            this.progressRate = BigDecimal.valueOf(this.caseCnt)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(this.baseCnt), 0, RoundingMode.HALF_UP);
        }
    }
}
