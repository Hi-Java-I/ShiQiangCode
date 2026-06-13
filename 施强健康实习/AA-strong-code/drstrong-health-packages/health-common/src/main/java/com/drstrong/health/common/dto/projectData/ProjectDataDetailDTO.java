package com.drstrong.health.common.dto.projectData;

import com.drstrong.health.common.enums.ProjectDataDeatilEnum;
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
public class ProjectDataDetailDTO {

    @ApiModelProperty("统计对象 1:患者人次,2:问诊数3:处方数,4:订单数")
    private Integer category;

    @ApiModelProperty("统计对象数量")
    private Integer categoryCnt;

    @ApiModelProperty("标题")
    private String title;

    @ApiModelProperty(value = "较上个周期的人次变化")
    private Integer changeCnt;

    @ApiModelProperty(value = "上周期人次")
    private Integer lastCycleCnt;

    @ApiModelProperty(value = "较上个周期的人次变化百分比")
    private BigDecimal changeRate;

    public void setCategory(Integer category) {
        this.category = category;
        this.title = ProjectDataDeatilEnum.getNameByCode(category);
    }

    public void setLastCycleCnt(Integer lastCycleCnt) {
        this.lastCycleCnt = lastCycleCnt;
        if (lastCycleCnt == null){
            this.changeCnt = this.categoryCnt;
        }
        if (lastCycleCnt != null && this.categoryCnt != null) {
            this.changeCnt = this.categoryCnt - lastCycleCnt;
            this.changeRate = calculateIncreaseRatio(this.categoryCnt, this.lastCycleCnt);
        }
    }

    private BigDecimal calculateIncreaseRatio(Integer now, Integer last) {
        if (Objects.isNull(last) || last == 0) {
            //分母为0，则返回null
            return null;
        }
        BigDecimal current = new BigDecimal(now);
        BigDecimal previous = new BigDecimal(last);

        // 计算增长率 = [(当前值 - 前值) / 前值] × 100%
        return current.subtract(previous)
                .divide(previous, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .setScale(2, RoundingMode.HALF_UP);
    }
}
