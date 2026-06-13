package com.drstrong.health.common.request.combination;

import com.drstrong.health.common.vo.combination.CombinationMedicationVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/1/9 13:44
 * @ClassName: CalculateCombinationTotalPriceRequest
 * @Description : 计算组合方总价Request类
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("计算组合方总价Request类")
public class CalculateCombinationTotalPriceRequest {

    @ApiModelProperty("组合方ID")
    private Long combinationId;

    @ApiModelProperty("业务Code")
    private String businessCode;

    @ApiModelProperty("组合方药品List")
    private List<CombinationMedicationVO> combinationMedicationList;

    public CalculateCombinationTotalPriceRequest(Long combinationId, List<CombinationMedicationVO> combinationMedicationList) {
        this.combinationId = combinationId;
        this.combinationMedicationList = combinationMedicationList;
    }
}
